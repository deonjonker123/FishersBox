package com.misterd.fishersbox.gui.custom;

import com.misterd.fishersbox.blockentity.custom.TrapBlockEntity;
import com.misterd.fishersbox.data.TrapTier;
import com.misterd.fishersbox.gui.FBMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class TrapMenu extends AbstractContainerMenu {
    private static final int PLAYER_SLOTS = 36;
    private static final int SLOT_SIZE = 18;
    private static final int STORAGE_X = 8;
    private static final int STORAGE_Y = 30;
    private static final int BAIT_Y = 8;
    private static final int INVENTORY_X = 8;

    public final TrapBlockEntity blockEntity;
    private final Level level;
    private final TrapTier tier;
    private final ContainerData data;

    public TrapMenu(int containerId, Inventory inventory, FriendlyByteBuf extraData) {
        this(containerId, inventory, inventory.player.level().getBlockEntity(extraData.readBlockPos()), new SimpleContainerData(3));
    }

    public TrapMenu(int containerId, Inventory inventory, BlockEntity blockEntity, ContainerData data) {
        super(FBMenuTypes.TRAP_MENU.get(), containerId);
        this.blockEntity = (TrapBlockEntity) blockEntity;
        this.level = inventory.player.level();
        this.tier = this.blockEntity.getTier();
        this.data = data;

        addPlayerInventory(inventory);
        addTrapSlots();
        addDataSlots(data);
    }

    public int getScaledProgress(int width) {
        int progress = data.get(0);
        int max = data.get(1);
        return max > 0 ? Math.min(width, progress * width / max) : 0;
    }

    public int getProgressPercent() {
        int max = data.get(1);
        return max > 0 ? Math.min(100, data.get(0) * 100 / max) : 0;
    }

    public int getSecondsRemaining() {
        return Math.max(0, data.get(1) - data.get(0) + 19) / 20;
    }

    public TrapBlockEntity.Status getStatus() {
        TrapBlockEntity.Status[] values = TrapBlockEntity.Status.values();
        int index = data.get(2);
        return index >= 0 && index < values.length ? values[index] : TrapBlockEntity.Status.NO_LIQUID;
    }

    public TrapTier getTier() {
        return tier;
    }

    public static int getImageHeight(TrapTier tier) {
        return 128 + tier.getStorageRows() * SLOT_SIZE;
    }

    public static int getInventoryY(TrapTier tier) {
        return 45 + tier.getStorageRows() * SLOT_SIZE;
    }

    public static int getBaitX(TrapTier tier) {
        return 170 - tier.getBaitSlots() * SLOT_SIZE;
    }

    private void addPlayerInventory(Inventory inventory) {
        int inventoryY = getInventoryY(tier);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, INVENTORY_X + col * SLOT_SIZE, inventoryY + row * SLOT_SIZE));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, INVENTORY_X + col * SLOT_SIZE, inventoryY + 59));
        }
    }

    private void addTrapSlots() {
        int baitSlots = tier.getBaitSlots();
        int baitX = getBaitX(tier);
        for (int i = 0; i < baitSlots; i++) {
            addSlot(new TrapSlot(blockEntity, i, baitX + i * SLOT_SIZE, BAIT_Y, true));
        }

        int index = baitSlots;
        for (int row = 0; row < tier.getStorageRows(); row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new TrapSlot(blockEntity, index++, STORAGE_X + col * SLOT_SIZE, STORAGE_Y + row * SLOT_SIZE, false));
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot source = slots.get(index);
        if (source == null || !source.hasItem()) return ItemStack.EMPTY;

        ItemStack stack = source.getItem();
        ItemStack copy = stack.copy();

        if (index < PLAYER_SLOTS) {
            if (!moveToBait(stack)) return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(stack, 0, PLAYER_SLOTS, true)) return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) source.set(ItemStack.EMPTY);
        else source.set(stack);

        source.onTake(player, stack);
        return copy;
    }

    private boolean moveToBait(ItemStack stack) {
        if (!blockEntity.isAcceptedBait(stack)) return false;
        boolean moved = false;

        for (int slot = 0; slot < tier.getBaitSlots() && !stack.isEmpty(); slot++) {
            ItemStack existing = blockEntity.getStack(slot);
            if (existing.isEmpty() || !ItemStack.isSameItemSameComponents(existing, stack)) continue;
            moved |= insertInto(slot, stack);
        }
        for (int slot = 0; slot < tier.getBaitSlots() && !stack.isEmpty(); slot++) {
            if (!blockEntity.getStack(slot).isEmpty()) continue;
            moved |= insertInto(slot, stack);
        }

        return moved;
    }

    private boolean insertInto(int slot, ItemStack stack) {
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = blockEntity.inventory.insert(slot, ItemResource.of(stack), stack.getCount(), tx);
            if (inserted == 0) return false;
            tx.commit();
            stack.shrink(inserted);
            return true;
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                player, blockEntity.getBlockState().getBlock());
    }

    private static class TrapSlot extends Slot {
        private final TrapBlockEntity trap;
        private final int index;
        private final boolean bait;

        TrapSlot(TrapBlockEntity trap, int index, int x, int y, boolean bait) {
            super(new SimpleContainer(trap.getTotalSlots()), index, x, y);
            this.trap = trap;
            this.index = index;
            this.bait = bait;
        }

        @Override
        public ItemStack getItem() {
            return trap.getStack(index);
        }

        @Override
        public boolean hasItem() {
            return !trap.getStack(index).isEmpty();
        }

        @Override
        public void set(ItemStack stack) {
            ItemStack existing = trap.getStack(index);
            try (Transaction tx = Transaction.openRoot()) {
                if (!existing.isEmpty()) {
                    trap.inventory.extract(index, ItemResource.of(existing), existing.getCount(), tx);
                }
                if (!stack.isEmpty()) {
                    trap.inventory.insert(index, ItemResource.of(stack), stack.getCount(), tx);
                }
                tx.commit();
            }
            setChanged();
        }

        @Override
        public void setChanged() {
            trap.setChanged();
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return bait && trap.inventory.isValid(index, ItemResource.of(stack));
        }

        @Override
        public boolean mayPickup(Player player) {
            return hasItem();
        }

        @Override
        public ItemStack remove(int amount) {
            ItemStack existing = getItem();
            if (existing.isEmpty()) return ItemStack.EMPTY;
            int toExtract = Math.min(amount, existing.getCount());
            try (Transaction tx = Transaction.openRoot()) {
                int extracted = trap.inventory.extract(index, ItemResource.of(existing), toExtract, tx);
                tx.commit();
                return existing.copyWithCount(extracted);
            }
        }

        @Override
        public int getMaxStackSize() {
            return (int) trap.inventory.getCapacityAsLong(index, trap.inventory.getResource(index));
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return (int) trap.inventory.getCapacityAsLong(index, ItemResource.of(stack));
        }
    }
}