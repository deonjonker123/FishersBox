package com.misterd.fishersbox.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CatchableResolver {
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
        new Walker(server, ops, chances).table(key, 1.0F);
        List<CatchEntry> entries = new ArrayList<>();
        chances.forEach((item, chance) -> entries.add(new CatchEntry(new ItemStack(item), chance)));
        entries.sort(Comparator.comparingDouble(CatchEntry::chance).reversed());
        return entries;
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