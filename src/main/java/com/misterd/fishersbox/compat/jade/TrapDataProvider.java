package com.misterd.fishersbox.compat.jade;

import com.misterd.fishersbox.blockentity.custom.TrapBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public enum TrapDataProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof TrapBlockEntity trap)) return;
        data.putInt("Progress", trap.getProgress());
        data.putInt("CatchTicks", trap.getTier().getCatchTicks());
        data.put("Bait", accessor.encodeAsNbt(ItemStack.OPTIONAL_STREAM_CODEC, trap.getActiveBait()));
    }

    @Override
    public Identifier getUid() {
        return TrapInfoProvider.UID;
    }
}