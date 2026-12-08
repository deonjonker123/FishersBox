package com.misterd.fishersbox.item.custom;

import com.misterd.fishersbox.blockentity.custom.TrapBlockEntity;
import com.misterd.fishersbox.component.FBDataComponents;
import com.misterd.fishersbox.data.BaitType;
import com.misterd.fishersbox.data.TackleBoxContents;
import com.misterd.fishersbox.gui.custom.TackleBoxMenu;
import com.misterd.fishersbox.item.FBItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

public class TackleBoxItem extends Item {
    public TackleBoxItem(Properties properties) {
        super(properties);
    }

    public static TackleBoxContents getContents(ItemStack stack) {
        return stack.getOrDefault(FBDataComponents.TACKLE_BOX_CONTENTS.get(), TackleBoxContents.EMPTY);
    }

    public static void setContents(ItemStack stack, TackleBoxContents contents) {
        stack.set(FBDataComponents.TACKLE_BOX_CONTENTS.get(), contents);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ItemStack stack = player.getItemInHand(hand);

        if (player.isShiftKeyDown()) {
            TackleBoxContents contents = getContents(stack).cycleSelected();
            setContents(stack, contents);
            player.sendOverlayMessage(Component.translatable("message.fishersbox.tackle_box.selected",
                    FBItems.baitName(contents.selected())).withStyle(ChatFormatting.AQUA));
            return InteractionResult.SUCCESS;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inventory, p) -> new TackleBoxMenu(id, inventory, hand),
                    stack.getHoverName()), buf -> buf.writeEnum(hand));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) return InteractionResult.PASS;
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof TrapBlockEntity trap)) return InteractionResult.PASS;
        if (context.getLevel().isClientSide()) return InteractionResult.SUCCESS;

        ItemStack stack = context.getItemInHand();
        TackleBoxContents contents = getContents(stack);
        Map<BaitType, Integer> counts = new EnumMap<>(BaitType.class);
        counts.putAll(contents.counts());

        int moved = refillOccupied(trap, counts) + fillEmpty(trap, counts, contents.selected());
        setContents(stack, contents.withCounts(counts));

        player.sendOverlayMessage(moved > 0
                ? Component.translatable("message.fishersbox.tackle_box.restocked", moved).withStyle(ChatFormatting.GREEN)
                : Component.translatable("message.fishersbox.tackle_box.nothing").withStyle(ChatFormatting.GRAY));
        return InteractionResult.SUCCESS;
    }

    private static int refillOccupied(TrapBlockEntity trap, Map<BaitType, Integer> counts) {
        int moved = 0;
        for (int slot = 0; slot < trap.getBaitSlots(); slot++) {
            ItemStack existing = trap.getStack(slot);
            if (!(existing.getItem() instanceof BaitItem bait)) continue;
            BaitType type = bait.getBaitType();
            int amount = Math.min(existing.getMaxStackSize() - existing.getCount(), counts.getOrDefault(type, 0));
            if (amount <= 0) continue;
            int inserted = trap.insertBait(slot, new ItemStack(existing.getItem(), amount));
            counts.merge(type, -inserted, Integer::sum);
            moved += inserted;
        }
        return moved;
    }

    private static int fillEmpty(TrapBlockEntity trap, Map<BaitType, Integer> counts, BaitType selected) {
        Item item = FBItems.baitItem(selected);
        if (!trap.isAcceptedBait(new ItemStack(item))) return 0;
        int moved = 0;
        for (int slot = 0; slot < trap.getBaitSlots(); slot++) {
            if (!trap.getStack(slot).isEmpty()) continue;
            int amount = Math.min(item.getDefaultMaxStackSize(), counts.getOrDefault(selected, 0));
            if (amount <= 0) break;
            int inserted = trap.insertBait(slot, new ItemStack(item, amount));
            counts.merge(selected, -inserted, Integer::sum);
            moved += inserted;
        }
        return moved;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> adder, TooltipFlag flag) {
        TackleBoxContents contents = getContents(stack);
        for (BaitType type : BaitType.values()) {
            int count = contents.count(type);
            if (count <= 0) continue;
            adder.accept(Component.translatable("tooltip.fishersbox.tackle_box.count",
                    FBItems.baitName(type), count, TackleBoxContents.CAPACITY).withStyle(ChatFormatting.GRAY));
        }
        adder.accept(Component.translatable("tooltip.fishersbox.tackle_box.selected",
                FBItems.baitName(contents.selected())).withStyle(ChatFormatting.AQUA));
        adder.accept(Component.translatable("tooltip.fishersbox.tackle_box.restock").withStyle(ChatFormatting.DARK_GRAY));
        adder.accept(Component.translatable("tooltip.fishersbox.tackle_box.cycle").withStyle(ChatFormatting.DARK_GRAY));
    }
}