package com.misterd.fishersbox.data;

import com.misterd.fishersbox.FishersBox;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public final class TrophyLoot {
    public static final ResourceKey<LootTable> MESSAGE_IN_A_BOTTLE = key("message_in_a_bottle");
    public static final ResourceKey<LootTable> OBSIDIAN_GEODE = key("obsidian_geode");

    private TrophyLoot() {
    }

    private static ResourceKey<LootTable> key(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(FishersBox.MODID, "gameplay/trophy/" + name));
    }
}