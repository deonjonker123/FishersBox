package com.misterd.fishersbox.item;

import com.misterd.fishersbox.FishersBox;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class FBCreativeTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FishersBox.MODID);

    public static final Supplier<CreativeModeTab> FISHERSBOX = CREATIVE_MODE_TAB.register("fishersbox_creativetab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(FBItems.WOOD_TRAP.get()))
                    .title(Component.translatable("creativetab.fishersbox"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(FBItems.WOOD_TRAP);
                        output.accept(FBItems.IRON_TRAP);
                        output.accept(FBItems.GOLD_TRAP);
                        output.accept(FBItems.DIAMOND_TRAP);
                        output.accept(FBItems.NETHERITE_TRAP);

                        output.accept(FBItems.BASIC_BAIT);
                        output.accept(FBItems.FISH_BAIT);
                        output.accept(FBItems.JUNK_BAIT);
                        output.accept(FBItems.TREASURE_BAIT);
                        output.accept(FBItems.MAGMA_BAIT);

                        output.accept(FBItems.TACKLE_BOX);
                        output.accept(FBItems.MESSAGE_IN_A_BOTTLE);
                        output.accept(FBItems.OBSIDIAN_GEODE);
                    }).build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }
}