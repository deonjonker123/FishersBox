package com.misterd.fishersbox.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootTable;

import java.io.Reader;
import java.util.*;

public final class CatchableResolver {
    private static final String ADD_TABLE = "neoforge:add_table";
    private static final Identifier GLM_INDEX = Identifier.fromNamespaceAndPath("neoforge", "loot_modifiers/global_loot_modifiers.json");

    private CatchableResolver() {
    }

    public static Map<BaitType, List<CatchEntry>> resolve(MinecraftServer server) {
        RegistryOps<JsonElement> ops = server.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        Map<BaitType, List<CatchEntry>> result = new EnumMap<>(BaitType.class);
        for (BaitType bait : BaitType.values()) {
            result.put(bait, resolveTable(server, ops, bait.getLootTable()));
        }
        return result;
    }

    public static Map<TrophyType, List<CatchEntry>> resolveTrophies(MinecraftServer server) {
        RegistryOps<JsonElement> ops = server.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        Map<TrophyType, List<CatchEntry>> result = new EnumMap<>(TrophyType.class);
        for (TrophyType trophy : TrophyType.values()) {
            result.put(trophy, resolveTable(server, ops, trophy.getLootTable()));
        }
        return result;
    }

    private static List<CatchEntry> resolveTable(MinecraftServer server, RegistryOps<JsonElement> ops, ResourceKey<LootTable> key) {
        Map<Item, Float> chances = new LinkedHashMap<>();
        Walker walker = new Walker(server, ops, chances);
        walker.table(key, 1.0F);
        addModifierTables(walker, key);
        List<CatchEntry> entries = new ArrayList<>();
        chances.forEach((item, chance) -> entries.add(new CatchEntry(new ItemStack(item), chance)));
        entries.sort(Comparator.comparingDouble(CatchEntry::chance).reversed());
        return entries;
    }

    private static void addModifierTables(Walker walker, ResourceKey<LootTable> target) {
        ResourceManager resources = walker.server().getResourceManager();
        for (Identifier id : modifierIds(resources)) {
            Identifier file = Identifier.fromNamespaceAndPath(id.getNamespace(), "loot_modifiers/" + id.getPath() + ".json");
            readJson(resources.getResource(file))
                    .filter(JsonElement::isJsonObject)
                    .map(JsonElement::getAsJsonObject)
                    .ifPresent(json -> modifierJson(walker, json, target));
        }
    }

    private static Set<Identifier> modifierIds(ResourceManager resources) {
        Set<Identifier> ids = new LinkedHashSet<>();
        for (Resource resource : resources.getResourceStack(GLM_INDEX)) {
            readJson(Optional.of(resource)).filter(JsonElement::isJsonObject).map(JsonElement::getAsJsonObject).ifPresent(index -> {
                if (index.has("replace") && index.get("replace").getAsBoolean()) ids.clear();
                if (!index.has("entries")) return;
                for (JsonElement entry : index.getAsJsonArray("entries")) {
                    Identifier id = Identifier.tryParse(entry.getAsString());
                    if (id != null) ids.add(id);
                }
            });
        }
        return ids;
    }

    private static Optional<JsonElement> readJson(Optional<Resource> resource) {
        if (resource.isEmpty()) return Optional.empty();
        try (Reader reader = resource.get().openAsReader()) {
            return Optional.of(JsonParser.parseReader(reader));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private static void modifierJson(Walker walker, JsonObject json, ResourceKey<LootTable> target) {
        if (!ADD_TABLE.equals(str(json, "type")) || !json.has("table") || !json.has("conditions")) return;
        float chance = conditionChance(json.getAsJsonArray("conditions"), target);
        if (chance <= 0.0F) return;
        walker.table(tableKey(json.get("table")), chance);
    }

    private static float conditionChance(JsonArray conditions, ResourceKey<LootTable> target) {
        boolean matched = false;
        float chance = 1.0F;
        for (JsonElement element : conditions) {
            if (!element.isJsonObject()) continue;
            JsonObject condition = element.getAsJsonObject();
            switch (str(condition, "condition")) {
                case "neoforge:loot_table_id" -> {
                    if (!condition.has("loot_table_id") || !tableKey(condition.get("loot_table_id")).equals(target)) return 0.0F;
                    matched = true;
                }
                case "minecraft:random_chance" -> chance *= number(condition.get("chance"));
                case "minecraft:random_chance_with_enchanted_bonus" -> chance *= number(condition.get("unenchanted_chance"));
                default -> {
                }
            }
        }
        return matched ? chance : 0.0F;
    }

    private static ResourceKey<LootTable> tableKey(JsonElement id) {
        return ResourceKey.create(Registries.LOOT_TABLE, Identifier.parse(id.getAsString()));
    }

    private static float number(JsonElement element) {
        if (element == null) return 1.0F;
        if (element.isJsonPrimitive()) return element.getAsFloat();
        if (!element.isJsonObject()) return 1.0F;
        JsonObject obj = element.getAsJsonObject();
        return switch (str(obj, "type")) {
            case "minecraft:constant" -> number(obj.get("value"));
            case "minecraft:uniform" -> (number(obj.get("min")) + number(obj.get("max"))) / 2.0F;
            default -> 1.0F;
        };
    }

    private static String str(JsonObject obj, String key) {
        JsonElement value = obj.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : "";
    }

    private record Walker(MinecraftServer server, RegistryOps<JsonElement> ops, Map<Item, Float> out, Set<ResourceKey<LootTable>> visited) {
        Walker(MinecraftServer server, RegistryOps<JsonElement> ops, Map<Item, Float> out) {
            this(server, ops, out, new HashSet<>());
        }

        void table(ResourceKey<LootTable> key, float chance) {
            if (!visited.add(key)) return;
            LootTable table = server.reloadableRegistries().getLootTable(key);
            LootTable.DIRECT_CODEC.encodeStart(ops, table).result().ifPresent(json -> tableJson(json, chance));
            visited.remove(key);
        }

        void tableJson(JsonElement json, float chance) {
            if (!json.isJsonObject() || !json.getAsJsonObject().has("pools")) return;
            for (JsonElement pool : json.getAsJsonObject().getAsJsonArray("pools")) {
                if (pool.isJsonObject() && pool.getAsJsonObject().has("entries")) {
                    entries(pool.getAsJsonObject().getAsJsonArray("entries"), chance);
                }
            }
        }

        void entries(JsonArray entries, float chance) {
            int total = 0;
            for (JsonElement entry : entries) total += weight(entry);
            if (total <= 0) return;
            for (JsonElement entry : entries) {
                entry(entry, chance * weight(entry) / total);
            }
        }

        void entry(JsonElement element, float chance) {
            if (!element.isJsonObject()) return;
            JsonObject entry = element.getAsJsonObject();
            String type = entry.has("type") ? entry.get("type").getAsString() : "";
            switch (type) {
                case "minecraft:item" -> item(Identifier.parse(entry.get("name").getAsString()), chance);
                case "minecraft:tag" -> tag(Identifier.parse(entry.get("name").getAsString()), chance);
                case "minecraft:loot_table" -> {
                    JsonElement value = entry.get("value");
                    if (value == null) return;
                    if (value.isJsonPrimitive()) {
                        table(ResourceKey.create(Registries.LOOT_TABLE, Identifier.parse(value.getAsString())), chance);
                    } else {
                        tableJson(value, chance);
                    }
                }
                case "minecraft:alternatives", "minecraft:group", "minecraft:sequence" -> {
                    if (!entry.has("children")) return;
                    for (JsonElement child : entry.getAsJsonArray("children")) {
                        entry(child, chance);
                    }
                }
                default -> {
                }
            }
        }

        void item(Identifier id, float chance) {
            Item item = BuiltInRegistries.ITEM.getValue(id);
            if (item == Items.AIR) return;
            out.merge(item, chance, Float::sum);
        }

        void tag(Identifier id, float chance) {
            for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.create(Registries.ITEM, id))) {
                item(BuiltInRegistries.ITEM.getKey(holder.value()), chance);
            }
        }

        static int weight(JsonElement element) {
            if (!element.isJsonObject() || !element.getAsJsonObject().has("weight")) return 1;
            return element.getAsJsonObject().get("weight").getAsInt();
        }
    }
}