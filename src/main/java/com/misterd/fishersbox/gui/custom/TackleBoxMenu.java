package com.misterd.fishersbox.gui.custom;

import com.misterd.fishersbox.data.BaitType;
import com.misterd.fishersbox.data.TackleBoxContents;
import com.misterd.fishersbox.gui.FBMenuTypes;
import com.misterd.fishersbox.item.FBItems;
import com.misterd.fishersbox.item.custom.BaitItem;
import com.misterd.fishersbox.item.custom.TackleBoxItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class TackleBoxMenu extends AbstractContainerMenu {
    public static final int BOX_X = 44;
    public static final int BOX_Y = 19;
    private static final int SLOT_SIZE = 18;
    private static final int INVENTORY_X = 8;
    private static final int INVENTORY_Y = 52;
    private static final int HOTBAR_Y = 111;
    public static final int BOX_SLOTS = 5;
    private static final int OFFHAND_BUTTON = 40;

    private final Player player;
    private final InteractionHand hand;
    private final int lockedSlot;

    public TackleBoxMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf extraData) {
        this(containerId, inventory, extraData.readEnum(InteractionHand.class));
    }

    public TackleBoxMenu(int containerId, Inventory inventory, InteractionHand hand) {
        super(FBMenuTypes.TACKLE_BOX_MENU.get(), containerId);
        this.player = inventory.player;
        this.hand = hand;
        this.lockedSlot = hand == InteractionHand.MAIN_HAND ? inventory.getSelectedSlot() : -1;

        Container dummy = new SimpleContainer(BOX_SLOTS);
        for (BaitType type : BaitType.values()) {
            addSlot(new BoxSlot(dummy, type, BOX_X + type.ordinal() * SLOT_SIZE, BOX_Y));
        }
        addPlayerInventory(inventory);
    }

    private void addPlayerInventory(Inventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, INVENTORY_X + col * SLOT_SIZE, INVENTORY_Y + row * SLOT_SIZE));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(col == lockedSlot
                    ? new LockedSlot(inventory, col, INVENTORY_X + col * SLOT_SIZE, HOTBAR_Y)
                    : new Slot(inventory, col, INVENTORY_X + col * SLOT_SIZE, HOTBAR_Y));
        }
    }

    private ItemStack getBox() {
        return player.getItemInHand(hand);
    }

    public TackleBoxContents getContents() {
        return TackleBoxItem.getContents(getBox());
    }

    private void setContents(TackleBoxContents contents) {
        ItemStack box = getBox();
        if (box.is(FBItems.TACKLE_BOX.get())) TackleBoxItem.setContents(box, contents);
    }

    @Override
    public void clicked(int slotId, int button, ContainerInput input, Player player) {
        if (input == ContainerInput.SWAP && (button == lockedSlot || (hand == InteractionHand.OFF_HAND && button == OFFHAND_BUTTON))) return;
        if (slotId >= 0 && slotId < slots.size() && slots.get(slotId) instanceof LockedSlot) return;
        super.clicked(slotId, button, input, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot source = slots.get(index);
        if (source == null || !source.hasItem()) return ItemStack.EMPTY;

        if (source instanceof BoxSlot boxSlot) {
            Item item = FBItems.baitItem(boxSlot.type);
            int available = getContents().count(boxSlot.type);
            ItemStack moving = new ItemStack(item, Math.min(available, item.getDefaultMaxStackSize()));
            int before = moving.getCount();
            if (!moveItemStackTo(moving, BOX_SLOTS, slots.size(), true)) return ItemStack.EMPTY;
            int moved = before - moving.getCount();
            setContents(getContents().withCount(boxSlot.type, available - moved));
            return new ItemStack(item, moved);
        }

        ItemStack stack = source.getItem();
        if (!(stack.getItem() instanceof BaitItem bait)) return ItemStack.EMPTY;
        BaitType type = bait.getBaitType();
        TackleBoxContents contents = getContents();
        int amount = Math.min(contents.space(type), stack.getCount());
        if (amount <= 0) return ItemStack.EMPTY;
        setContents(contents.withCount(type, contents.count(type) + amount));
        stack.shrink(amount);
        source.setChanged();
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return !(slot instanceof BoxSlot) && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public boolean stillValid(Player player) {
        return getBox().is(FBItems.TACKLE_BOX.get());
    }

    private class BoxSlot extends Slot {
        private final BaitType type;

        BoxSlot(Container container, BaitType type, int x, int y) {
            super(container, type.ordinal(), x, y);
            this.type = type;
        }

        @Override
        public ItemStack getItem() {
            int count = getContents().count(type);
            return count > 0 ? new ItemStack(FBItems.baitItem(type), count) : ItemStack.EMPTY;
        }

        @Override
        public boolean hasItem() {
            return getContents().count(type) > 0;
        }

        @Override
        public void set(ItemStack stack) {
            if (!stack.isEmpty() && !stack.is(FBItems.baitItem(type))) return;
            setContents(getContents().withCount(type, stack.getCount()));
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.is(FBItems.baitItem(type));
        }

        @Override
        public ItemStack remove(int amount) {
            Item item = FBItems.baitItem(type);
            int count = getContents().count(type);
            int taken = Math.min(Math.min(amount, count), item.getDefaultMaxStackSize());
            if (taken <= 0) return ItemStack.EMPTY;
            setContents(getContents().withCount(type, count - taken));
            return new ItemStack(item, taken);
        }

        @Override
        public int getMaxStackSize() {
            return TackleBoxContents.CAPACITY;
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return TackleBoxContents.CAPACITY;
        }
    }

    private static class LockedSlot extends Slot {
        LockedSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }
}