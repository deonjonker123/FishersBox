package com.misterd.fishersbox.datagen.custom;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.block.FBBlocks;
import com.misterd.fishersbox.item.FBItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

import java.util.stream.Stream;

public class FBModelProvider extends ModelProvider {
    public FBModelProvider(PackOutput output) {
        super(output, FishersBox.MODID);
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return FBBlocks.BLOCKS.getEntries().stream();
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        trap(blockModels, FBBlocks.WOOD_TRAP.get());
        trap(blockModels, FBBlocks.IRON_TRAP.get());
        trap(blockModels, FBBlocks.GOLD_TRAP.get());
        trap(blockModels, FBBlocks.DIAMOND_TRAP.get());
        trap(blockModels, FBBlocks.NETHERITE_TRAP.get());

        itemModels.generateFlatItem(FBItems.BASIC_BAIT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(FBItems.FISH_BAIT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(FBItems.JUNK_BAIT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(FBItems.TREASURE_BAIT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(FBItems.MAGMA_BAIT.get(), ModelTemplates.FLAT_ITEM);

        itemModels.generateFlatItem(FBItems.TACKLE_BOX.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(FBItems.MESSAGE_IN_A_BOTTLE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(FBItems.OBSIDIAN_GEODE.get(), ModelTemplates.FLAT_ITEM);
    }

    private void trap(BlockModelGenerators blockModels, Block block) {
        Identifier model = ModelLocationUtils.getModelLocation(block);
        blockModels.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(model)));
        blockModels.registerSimpleItemModel(block, model);
    }
}