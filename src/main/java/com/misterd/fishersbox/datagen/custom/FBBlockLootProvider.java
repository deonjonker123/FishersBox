package com.misterd.fishersbox.datagen.custom;

import com.misterd.fishersbox.block.FBBlocks;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

import java.util.Set;

public class FBBlockLootProvider extends BlockLootSubProvider {
    public FBBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(FBBlocks.WOOD_TRAP.get());
        dropSelf(FBBlocks.IRON_TRAP.get());
        dropSelf(FBBlocks.GOLD_TRAP.get());
        dropSelf(FBBlocks.DIAMOND_TRAP.get());
        dropSelf(FBBlocks.NETHERITE_TRAP.get());
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return FBBlocks.BLOCKS.getEntries()
                .stream()
                .map(Holder::value)
                .toList();
    }
}