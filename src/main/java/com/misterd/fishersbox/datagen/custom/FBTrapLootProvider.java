package com.misterd.fishersbox.datagen.custom;

import com.misterd.fishersbox.data.BaitType;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.function.BiConsumer;

public class FBTrapLootProvider implements LootTableSubProvider {
    public FBTrapLootProvider(HolderLookup.Provider registries) {
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(BaitType.BASIC.getLootTable(), table(
                nested(BuiltInLootTables.FISHING_JUNK, 10, -2),
                nested(BuiltInLootTables.FISHING_TREASURE, 5, 2),
                nested(BuiltInLootTables.FISHING_FISH, 85, -1)));

        output.accept(BaitType.FISH.getLootTable(), table(
                nested(BuiltInLootTables.FISHING_FISH, 1, 0)));

        output.accept(BaitType.JUNK.getLootTable(), table(
                nested(BuiltInLootTables.FISHING_JUNK, 1, 0)));

        output.accept(BaitType.TREASURE.getLootTable(), table(
                nested(BuiltInLootTables.FISHING_TREASURE, 25, 2),
                nested(BuiltInLootTables.FISHING_FISH, 75, -1)));

        output.accept(BaitType.MAGMA.getLootTable(), table(
                item(Items.NETHERRACK, 180),
                item(Items.BASALT, 150),
                item(Items.BLACKSTONE, 150),
                item(Items.GOLD_NUGGET, 150, 1, 4),
                item(Items.QUARTZ, 120, 1, 3),
                item(Items.MAGMA_CREAM, 80),
                item(Items.BLAZE_POWDER, 60),
                item(Items.GLOWSTONE_DUST, 60, 1, 3),
                item(Items.NETHER_WART, 50, 1, 2),
                item(Items.BONE_BLOCK, 40),
                item(Items.GOLD_INGOT, 30),
                item(Items.GHAST_TEAR, 20),
                item(Items.ENDER_PEARL, 20),
                item(Items.CRYING_OBSIDIAN, 20),
                item(Items.NETHERITE_SCRAP, 1),
                item(Items.MUSIC_DISC_PIGSTEP, 1),
                item(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, 1)));
    }

    private static LootTable.Builder table(LootPoolEntryContainer.Builder<?>... entries) {
        LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1));
        for (LootPoolEntryContainer.Builder<?> entry : entries) {
            pool.add(entry);
        }
        return LootTable.lootTable().withPool(pool);
    }

    private static LootPoolEntryContainer.Builder<?> nested(ResourceKey<LootTable> table, int weight, int quality) {
        return NestedLootTable.lootTableReference(table).setWeight(weight).setQuality(quality);
    }

    private static LootPoolEntryContainer.Builder<?> item(Item item, int weight) {
        return LootItem.lootTableItem(item).setWeight(weight);
    }

    private static LootPoolEntryContainer.Builder<?> item(Item item, int weight, int min, int max) {
        return LootItem.lootTableItem(item).setWeight(weight)
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)));
    }
}