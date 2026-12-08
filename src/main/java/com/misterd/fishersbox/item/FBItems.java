package com.misterd.fishersbox.item;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.block.FBBlocks;
import com.misterd.fishersbox.data.BaitType;
import com.misterd.fishersbox.data.TrophyLoot;
import com.misterd.fishersbox.data.TrophyType;
import com.misterd.fishersbox.item.custom.BaitItem;
import com.misterd.fishersbox.item.custom.TackleBoxItem;
import com.misterd.fishersbox.item.custom.TrapBlockItem;
import com.misterd.fishersbox.item.custom.TrophyItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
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

    public static final DeferredItem<TackleBoxItem> TACKLE_BOX = ITEMS.registerItem("tackle_box",
            props -> new TackleBoxItem(props.stacksTo(1)));

    public static final DeferredItem<TrophyItem> MESSAGE_IN_A_BOTTLE = ITEMS.registerItem("message_in_a_bottle",
            props -> new TrophyItem(TrophyLoot.MESSAGE_IN_A_BOTTLE, Items.GLASS_BOTTLE, props.rarity(Rarity.EPIC)));

    public static final DeferredItem<TrophyItem> OBSIDIAN_GEODE = ITEMS.registerItem("obsidian_geode",
            props -> new TrophyItem(TrophyLoot.OBSIDIAN_GEODE, Items.OBSIDIAN, props.rarity(Rarity.EPIC).fireResistant()));

    public static TrophyItem trophyItem(TrophyType type) {
        return switch (type) {
            case MESSAGE_IN_A_BOTTLE -> MESSAGE_IN_A_BOTTLE.get();
            case OBSIDIAN_GEODE -> OBSIDIAN_GEODE.get();
        };
    }

    public static Item baitItem(BaitType type) {
        return switch (type) {
            case BASIC -> BASIC_BAIT.get();
            case FISH -> FISH_BAIT.get();
            case JUNK -> JUNK_BAIT.get();
            case TREASURE -> TREASURE_BAIT.get();
            case MAGMA -> MAGMA_BAIT.get();
        };
    }

    public static Component baitName(BaitType type) {
        return new ItemStack(baitItem(type)).getHoverName();
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}