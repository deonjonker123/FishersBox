package com.misterd.fishersbox.item;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.block.FBBlocks;
import com.misterd.fishersbox.data.BaitType;
import com.misterd.fishersbox.item.custom.BaitItem;
import com.misterd.fishersbox.item.custom.TrapBlockItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class FBItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FishersBox.MODID);

    public static final DeferredItem<TrapBlockItem> WOOD_TRAP = ITEMS.registerItem("wood_trap",
            props -> new TrapBlockItem(FBBlocks.WOOD_TRAP.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<TrapBlockItem> IRON_TRAP = ITEMS.registerItem("iron_trap",
            props -> new TrapBlockItem(FBBlocks.IRON_TRAP.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<TrapBlockItem> GOLD_TRAP = ITEMS.registerItem("gold_trap",
            props -> new TrapBlockItem(FBBlocks.GOLD_TRAP.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<TrapBlockItem> DIAMOND_TRAP = ITEMS.registerItem("diamond_trap",
            props -> new TrapBlockItem(FBBlocks.DIAMOND_TRAP.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredItem<TrapBlockItem> NETHERITE_TRAP = ITEMS.registerItem("netherite_trap",
            props -> new TrapBlockItem(FBBlocks.NETHERITE_TRAP.get(), props.useBlockDescriptionPrefix().fireResistant()));

    public static final DeferredItem<BaitItem> BASIC_BAIT = ITEMS.registerItem("basic_bait",
            props -> new BaitItem(BaitType.BASIC, props));

    public static final DeferredItem<BaitItem> FISH_BAIT = ITEMS.registerItem("fish_bait",
            props -> new BaitItem(BaitType.FISH, props));

    public static final DeferredItem<BaitItem> JUNK_BAIT = ITEMS.registerItem("junk_bait",
            props -> new BaitItem(BaitType.JUNK, props));

    public static final DeferredItem<BaitItem> TREASURE_BAIT = ITEMS.registerItem("treasure_bait",
            props -> new BaitItem(BaitType.TREASURE, props));

    public static final DeferredItem<BaitItem> MAGMA_BAIT = ITEMS.registerItem("magma_bait",
            props -> new BaitItem(BaitType.MAGMA, props.fireResistant()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}