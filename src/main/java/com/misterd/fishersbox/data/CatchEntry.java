package com.misterd.fishersbox.data;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record CatchEntry(ItemStack stack, float chance) {
    public static final StreamCodec<RegistryFriendlyByteBuf, CatchEntry> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, CatchEntry::stack,
            ByteBufCodecs.FLOAT, CatchEntry::chance,
            CatchEntry::new
    );
}