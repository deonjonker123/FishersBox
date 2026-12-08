package com.misterd.fishersbox.compat.jade;

import com.misterd.fishersbox.FishersBox;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.TooltipPosition;
import snownee.jade.api.config.IPluginConfig;

public enum TrapStorageHider implements IBlockComponentProvider {
    INSTANCE;

    private static final Identifier UID = Identifier.fromNamespaceAndPath(FishersBox.MODID, "trap_storage_hider");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!accessor.showDetails()) tooltip.remove(JadeIds.UNIVERSAL_ITEM_STORAGE);
    }

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public int getDefaultPriority() {
        return TooltipPosition.BODY + 2000;
    }

    @Override
    public boolean isRequired() {
        return true;
    }
}