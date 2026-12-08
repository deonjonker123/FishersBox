package com.misterd.fishersbox.compat.jade;

import com.misterd.fishersbox.block.custom.TrapBlock;
import com.misterd.fishersbox.blockentity.custom.TrapBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class FBJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(TrapDataProvider.INSTANCE, TrapBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(TrapInfoProvider.INSTANCE, TrapBlock.class);
        registration.registerBlockComponent(TrapStorageHider.INSTANCE, TrapBlock.class);
    }
}