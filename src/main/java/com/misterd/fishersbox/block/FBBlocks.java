package com.misterd.fishersbox.block;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.block.custom.TrapBlock;
import com.misterd.fishersbox.data.TrapTier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.UnaryOperator;

public class FBBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FishersBox.MODID);

    public static final DeferredBlock<TrapBlock> WOOD_TRAP = registerTrap("wood_trap", TrapTier.WOOD,
            props -> props.mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD));

    public static final DeferredBlock<TrapBlock> IRON_TRAP = registerTrap("iron_trap", TrapTier.IRON,
            props -> props.mapColor(MapColor.METAL).strength(1.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL));

    public static final DeferredBlock<TrapBlock> GOLD_TRAP = registerTrap("gold_trap", TrapTier.GOLD,
            props -> props.mapColor(MapColor.GOLD).strength(1.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL));

    public static final DeferredBlock<TrapBlock> DIAMOND_TRAP = registerTrap("diamond_trap", TrapTier.DIAMOND,
            props -> props.mapColor(MapColor.DIAMOND).strength(1.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.METAL));

    public static final DeferredBlock<TrapBlock> NETHERITE_TRAP = registerTrap("netherite_trap", TrapTier.NETHERITE,
            props -> props.mapColor(MapColor.COLOR_BLACK).strength(1.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK));

    private static DeferredBlock<TrapBlock> registerTrap(String name, TrapTier tier, UnaryOperator<BlockBehaviour.Properties> properties) {
        return BLOCKS.register(name, id -> new TrapBlock(tier, properties.apply(BlockBehaviour.Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK, id))
                .noOcclusion())));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}