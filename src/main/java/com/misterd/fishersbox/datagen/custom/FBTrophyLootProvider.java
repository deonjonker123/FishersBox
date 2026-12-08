package com.misterd.fishersbox.datagen.custom;

import com.misterd.fishersbox.data.TrophyLoot;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SetNameFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.function.BiConsumer;

public class FBTrophyLootProvider implements LootTableSubProvider {
    private final HolderLookup.Provider registries;

    public FBTrophyLootProvider(HolderLookup.Provider registries) {
        this.registries = registries;
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(TrophyLoot.MESSAGE_IN_A_BOTTLE, table(
                item(Items.EMERALD, 25, 4, 12),
                LootItem.lootTableItem(Items.BOOK).setWeight(25)
                        .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, ConstantValue.exactly(30.0F))),
                item(Items.DIAMOND, 20, 1, 3),
                item(Items.WET_SPONGE, 12),
                LootItem.lootTableItem(Items.MAP).setWeight(10)
                        .apply(ExplorationMapFunction.makeExplorationMap()
                                .setDestination(StructureTags.ON_TREASURE_MAPS)
                                .setMapDecoration(MapDecorationTypes.RED_X)
                                .setZoom((byte) 1)
                                .setSkipKnownStructures(false))
                        .apply(SetNameFunction.setName(Component.translatable("filled_map.buried_treasure"), SetNameFunction.Target.ITEM_NAME)),
                item(Items.HEART_OF_THE_SEA, 8)));

        output.accept(TrophyLoot.OBSIDIAN_GEODE, table(
                item(Items.BLAZE_ROD, 25, 2, 6),
                item(Items.GHAST_TEAR, 15, 1, 3),
                item(Items.ANCIENT_DEBRIS, 15, 1, 2),
                item(Items.SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE, 6),
                item(Items.RIB_ARMOR_TRIM_SMITHING_TEMPLATE, 6),
                item(Items.WITHER_SKELETON_SKULL, 12),
                item(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, 10),
                item(Items.MUSIC_DISC_PIGSTEP, 6),
                item(Items.NETHERITE_INGOT, 5)));
    }

    private static LootTable.Builder table(LootPoolEntryContainer.Builder<?>... entries) {
        LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1));
        for (LootPoolEntryContainer.Builder<?> entry : entries) {
            pool.add(entry);
        }
        return LootTable.lootTable().withPool(pool);
    }

    private static LootPoolEntryContainer.Builder<?> item(Item item, int weight) {
        return LootItem.lootTableItem(item).setWeight(weight);
    }

    private static LootPoolEntryContainer.Builder<?> item(Item item, int weight, int min, int max) {
        return LootItem.lootTableItem(item).setWeight(weight)
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)));
    }
}