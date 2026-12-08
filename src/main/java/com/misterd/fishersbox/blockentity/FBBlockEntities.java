package com.misterd.fishersbox.blockentity;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.block.FBBlocks;
import com.misterd.fishersbox.blockentity.custom.TrapBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class FBBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, FishersBox.MODID);

    public static final Supplier<BlockEntityType<TrapBlockEntity>> TRAP_BE =
            BLOCK_ENTITIES.register("trap_be",
                    () -> new BlockEntityType<>(TrapBlockEntity::new,
                            FBBlocks.WOOD_TRAP.get(),
                            FBBlocks.IRON_TRAP.get(),
                            FBBlocks.GOLD_TRAP.get(),
                            FBBlocks.DIAMOND_TRAP.get(),
                            FBBlocks.NETHERITE_TRAP.get()));

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, TRAP_BE.get(),
                (blockEntity, direction) -> blockEntity.getItemHandler(direction));
    }

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
        eventBus.addListener(FBBlockEntities::registerCapabilities);
    }
}