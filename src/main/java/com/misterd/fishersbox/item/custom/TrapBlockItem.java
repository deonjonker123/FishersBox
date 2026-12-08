package com.misterd.fishersbox.item.custom;

import com.misterd.fishersbox.block.custom.TrapBlock;
import com.misterd.fishersbox.data.TrapTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class TrapBlockItem extends BlockItem {
    public TrapBlockItem(TrapBlock block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> adder, TooltipFlag flag) {
        TrapTier tier = ((TrapBlock) getBlock()).getTier();
        adder.accept(Component.translatable("tooltip.fishersbox.trap.catch_time", tier.getCatchTicks() / 20).withStyle(ChatFormatting.GRAY));
        adder.accept(Component.translatable("tooltip.fishersbox.trap.bait_slots", tier.getBaitSlots()).withStyle(ChatFormatting.GRAY));
        adder.accept(Component.translatable("tooltip.fishersbox.trap.storage_slots", tier.getStorageSlots()).withStyle(ChatFormatting.GRAY));
        if (tier.getBaitSaveChance() > 0) {
            adder.accept(Component.translatable("tooltip.fishersbox.trap.bait_save", Math.round(tier.getBaitSaveChance() * 100)).withStyle(ChatFormatting.GREEN));
        }
        if (tier.worksInLava()) {
            adder.accept(Component.translatable("tooltip.fishersbox.trap.lava").withStyle(ChatFormatting.GOLD));
        }
    }
}