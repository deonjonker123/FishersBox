package com.misterd.fishersbox.data;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public enum TrophyType {
    MESSAGE_IN_A_BOTTLE(TrophyLoot.MESSAGE_IN_A_BOTTLE, false),
    OBSIDIAN_GEODE(TrophyLoot.OBSIDIAN_GEODE, true);

    private final ResourceKey<LootTable> lootTable;
    private final boolean lava;

    TrophyType(ResourceKey<LootTable> lootTable, boolean lava) {
        this.lootTable = lootTable;
        this.lava = lava;
    }

    public ResourceKey<LootTable> getLootTable() {
        return lootTable;
    }

    public boolean isLava() {
        return lava;
    }
}