package com.misterd.fishersbox.datagen.custom;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.block.FBBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

import java.util.concurrent.CompletableFuture;

public class FBBlockTagProvider extends BlockTagsProvider {
    public FBBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, FishersBox.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(FBBlocks.WOOD_TRAP.get())
                .add(FBBlocks.IRON_TRAP.get())
                .add(FBBlocks.GOLD_TRAP.get())
                .add(FBBlocks.DIAMOND_TRAP.get())
                .add(FBBlocks.NETHERITE_TRAP.get());
    }
}