package com.misterd.fishersbox.compat.jade;

import com.misterd.fishersbox.FishersBox;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.JadeUI;

public enum TrapInfoProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final Identifier UID = Identifier.fromNamespaceAndPath(FishersBox.MODID, "trap");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains("CatchTicks")) return;

        ItemStack bait = data.get("Bait") == null ? ItemStack.EMPTY
                : accessor.decodeFromNbt(ItemStack.OPTIONAL_STREAM_CODEC, data.get("Bait")).orElse(ItemStack.EMPTY);
        if (bait.isEmpty()) {
            tooltip.add(Component.translatable("jade.fishersbox.no_bait").withStyle(ChatFormatting.RED));
            return;
        }

        int progress = data.getIntOr("Progress", 0);
        int catchTicks = Math.max(1, data.getIntOr("CatchTicks", 1));
        float fraction = Math.min(1.0F, (float) progress / catchTicks);

        tooltip.add(JadeUI.item(bait).alignSelfCenter());
        tooltip.append(JadeUI.progressArrow(fraction).alignSelfCenter().settings(settings -> settings.paddingHorizontal(3)));
        tooltip.append(JadeUI.text(Component.translatable("jade.fishersbox.progress", Math.round(fraction * 100))).alignSelfCenter());
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}