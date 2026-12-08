package com.misterd.fishersbox.component;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.data.TackleBoxContents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class FBDataComponents {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, FishersBox.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TackleBoxContents>> TACKLE_BOX_CONTENTS =
            DATA_COMPONENT_TYPES.register("tackle_box_contents",
                    () -> DataComponentType.<TackleBoxContents>builder()
                            .persistent(TackleBoxContents.CODEC)
                            .networkSynchronized(TackleBoxContents.STREAM_CODEC)
                            .cacheEncoding()
                            .build()
            );

    public static void register(IEventBus eventBus) {
        DATA_COMPONENT_TYPES.register(eventBus);
    }
}