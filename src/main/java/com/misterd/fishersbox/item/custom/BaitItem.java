package com.misterd.fishersbox.item.custom;

import com.misterd.fishersbox.data.BaitType;
import com.misterd.fishersbox.data.TrapTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class BaitItem extends Item {
    private final BaitType baitType;

    public BaitItem(BaitType baitType, Properties properties) {
        super(properties);
        this.baitType = baitType;
    }

    public BaitType getBaitType() {
        return baitType;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> adder, TooltipFlag flag) {
        adder.accept(Component.translatable("item.fishersbox." + baitType.getSerializedName() + "_bait.subtitle").withStyle(ChatFormatting.GRAY));
        if (baitType.isLava()) {
            adder.accept(Component.translatable("tooltip.fishersbox.bait.lava_only").withStyle(ChatFormatting.GOLD));
        } else if (baitType.getMinTier() != TrapTier.WOOD) {
            adder.accept(Component.translatable("tooltip.fishersbox.bait.min_tier",
                    Component.translatable("tier.fishersbox." + baitType.getMinTier().getSerializedName())).withStyle(ChatFormatting.GOLD));
        }
    }
}