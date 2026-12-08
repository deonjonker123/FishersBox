package com.misterd.fishersbox.blockentity.custom;

import com.misterd.fishersbox.block.custom.TrapBlock;
import com.misterd.fishersbox.blockentity.FBBlockEntities;
import com.misterd.fishersbox.config.Config;
import com.misterd.fishersbox.data.BaitType;
import com.misterd.fishersbox.data.TrapTier;
import com.misterd.fishersbox.gui.custom.TrapMenu;
import com.misterd.fishersbox.item.FBItems;
import com.misterd.fishersbox.item.custom.BaitItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

public class TrapBlockEntity extends BlockEntity implements MenuProvider {
    private static final int FLUID_CHECK_INTERVAL = 40;

    public enum Environment {
        NONE,
        WATER,
        LAVA
    }

    public enum Status {
        RUNNING,
        NO_LIQUID,
        NO_BAIT,
        STORAGE_FULL
    }

    private final TrapTier tier;
    private final int baitSlots;
    private final int totalSlots;
    public final ItemStacksResourceHandler inventory;
    private final ResourceHandler<ItemResource> automationHandler;

    private int progress = 0;
    private Status status = Status.NO_LIQUID;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> tier.getCatchTicks();
                case 2 -> status.ordinal();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) progress = value;
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    private int fluidCheckTimer = 0;
    private Environment environment = Environment.NONE;

    public TrapBlockEntity(BlockPos pos, BlockState state) {
        super(FBBlockEntities.TRAP_BE.get(), pos, state);
        this.tier = state.getBlock() instanceof TrapBlock trap ? trap.getTier() : TrapTier.WOOD;
        this.baitSlots = tier.getBaitSlots();
        this.totalSlots = baitSlots + tier.getStorageSlots();
        this.inventory = new ItemStacksResourceHandler(totalSlots) {
            @Override
            public boolean isValid(int index, ItemResource resource) {
                if (resource.isEmpty()) return false;
                if (index < baitSlots) return isAcceptedBait(resource.toStack());
                return true;
            }

            @Override
            protected void onContentsChanged(int index, ItemStack previousContents) {
                TrapBlockEntity.this.setChanged();
            }
        };
        this.automationHandler = createAutomationHandler();
    }

    public TrapTier getTier() {
        return tier;
    }

    public int getBaitSlots() {
        return baitSlots;
    }

    public int getTotalSlots() {
        return totalSlots;
    }

    public int getProgress() {
        return progress;
    }

    public Environment getEnvironment() {
        return environment;
    }

    public boolean isAcceptedBait(ItemStack stack) {
        return stack.getItem() instanceof BaitItem bait && tier.isAtLeast(bait.getBaitType().getMinTier());
    }

    public ResourceHandler<ItemResource> getItemHandler(@Nullable Direction direction) {
        return automationHandler;
    }

    private ResourceHandler<ItemResource> createAutomationHandler() {
        return new ResourceHandler<>() {
            @Override
            public int size() {
                return totalSlots;
            }

            @Override
            public ItemResource getResource(int index) {
                return inventory.getResource(index);
            }

            @Override
            public long getAmountAsLong(int index) {
                return inventory.getAmountAsLong(index);
            }

            @Override
            public long getCapacityAsLong(int index, ItemResource resource) {
                return inventory.getCapacityAsLong(index, resource);
            }

            @Override
            public boolean isValid(int index, ItemResource resource) {
                return index < baitSlots && inventory.isValid(index, resource);
            }

            @Override
            public int insert(int index, ItemResource resource, int amount, TransactionContext tx) {
                return index < baitSlots ? inventory.insert(index, resource, amount, tx) : 0;
            }

            @Override
            public int extract(int index, ItemResource resource, int amount, TransactionContext tx) {
                return index >= baitSlots ? inventory.extract(index, resource, amount, tx) : 0;
            }
        };
    }

    public ItemStack getStack(int slot) {
        ItemResource resource = inventory.getResource(slot);
        if (resource.isEmpty()) return ItemStack.EMPTY;
        ItemStack stack = resource.toStack();
        stack.setCount(inventory.getAmountAsInt(slot));
        return stack;
    }

    public void tick() {
        if (!(level instanceof ServerLevel serverLevel)) return;

        if (--fluidCheckTimer <= 0) {
            fluidCheckTimer = FLUID_CHECK_INTERVAL;
            environment = scanEnvironment();
        }
        if (environment == Environment.NONE) {
            status = Status.NO_LIQUID;
            return;
        }

        int baitSlot = findBaitSlot();
        if (baitSlot < 0) {
            status = Status.NO_BAIT;
            return;
        }
        if (!hasEmptyStorageSlot()) {
            status = Status.STORAGE_FULL;
            return;
        }
        status = Status.RUNNING;

        if (++progress < tier.getCatchTicks()) return;
        progress = 0;

        BaitType bait = ((BaitItem) getStack(baitSlot).getItem()).getBaitType();
        catchLoot(serverLevel, bait);
        rollTrophy(serverLevel, bait);
        if (serverLevel.getRandom().nextFloat() >= tier.getBaitSaveChance()) {
            consumeBait(baitSlot);
        }
        setChanged();
    }

    private Environment scanEnvironment() {
        if (getBlockState().getValue(TrapBlock.WATERLOGGED)) return Environment.WATER;
        if (tier.worksInLava() && TrapBlock.isTouchingLava(level, getBlockPos())) return Environment.LAVA;
        return Environment.NONE;
    }

    private int findBaitSlot() {
        boolean inLava = environment == Environment.LAVA;
        for (int i = 0; i < baitSlots; i++) {
            if (getStack(i).getItem() instanceof BaitItem bait && bait.getBaitType().canUseIn(tier, inLava)) return i;
        }
        return -1;
    }

    public ItemStack getActiveBait() {
        int slot = findBaitSlot();
        if (slot < 0) return ItemStack.EMPTY;
        ItemStack active = getStack(slot);
        int count = 0;
        for (int i = 0; i < baitSlots; i++) {
            ItemStack stack = getStack(i);
            if (ItemStack.isSameItemSameComponents(stack, active)) count += stack.getCount();
        }
        return active.copyWithCount(count);
    }

    private boolean hasEmptyStorageSlot() {
        for (int i = baitSlots; i < totalSlots; i++) {
            if (inventory.getResource(i).isEmpty()) return true;
        }
        return false;
    }

    private void catchLoot(ServerLevel serverLevel, BaitType bait) {
        LootTable table = serverLevel.getServer().reloadableRegistries().getLootTable(bait.getLootTable());
        LootParams params = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(getBlockPos()))
                .withParameter(LootContextParams.TOOL, new ItemStack(Items.FISHING_ROD))
                .create(LootContextParamSets.FISHING);
        for (ItemStack stack : table.getRandomItems(params)) {
            storeOrDrop(serverLevel, stack);
        }
        playCatchEffects(serverLevel);
    }

    private void rollTrophy(ServerLevel serverLevel, BaitType bait) {
        float chance = tier.getTrophyChance();
        if (environment == Environment.WATER && bait == BaitType.TREASURE) chance *= 2.0F;
        if (serverLevel.getRandom().nextFloat() >= chance) return;
        storeOrDrop(serverLevel, new ItemStack(environment == Environment.LAVA
                ? FBItems.OBSIDIAN_GEODE.get()
                : FBItems.MESSAGE_IN_A_BOTTLE.get()));
    }

    private void storeOrDrop(ServerLevel serverLevel, ItemStack stack) {
        int inserted = insertIntoStorage(stack);
        if (inserted < stack.getCount()) {
            BlockPos pos = getBlockPos();
            Containers.dropItemStack(serverLevel, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, stack.copyWithCount(stack.getCount() - inserted));
        }
    }

    private void playCatchEffects(ServerLevel serverLevel) {
        if (!Config.showCatchParticles()) return;
        BlockPos pos = getBlockPos();
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;
        if (environment == Environment.LAVA) {
            serverLevel.sendParticles(ParticleTypes.LAVA, x, y + 0.5, z, 4, 0.25, 0.1, 0.25, 0.0);
        } else {
            serverLevel.sendParticles(ParticleTypes.BUBBLE, x, y, z, 12, 0.3, 0.3, 0.3, 0.05);
        }
    }

    private int insertIntoStorage(ItemStack stack) {
        ItemResource resource = ItemResource.of(stack);
        int remaining = stack.getCount();

        for (int i = baitSlots; i < totalSlots && remaining > 0; i++) {
            ItemStack existing = getStack(i);
            if (existing.isEmpty() || !ItemStack.isSameItemSameComponents(existing, stack)) continue;
            int space = existing.getMaxStackSize() - existing.getCount();
            if (space <= 0) continue;
            remaining -= insertInto(i, resource, Math.min(space, remaining));
        }

        for (int i = baitSlots; i < totalSlots && remaining > 0; i++) {
            if (!inventory.getResource(i).isEmpty()) continue;
            remaining -= insertInto(i, resource, Math.min(stack.getMaxStackSize(), remaining));
        }

        return stack.getCount() - remaining;
    }

    private int insertInto(int slot, ItemResource resource, int amount) {
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = inventory.insert(slot, resource, amount, tx);
            tx.commit();
            return inserted;
        }
    }

    public int insertBait(int slot, ItemStack stack) {
        if (slot < 0 || slot >= baitSlots || stack.isEmpty()) return 0;
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = inventory.insert(slot, ItemResource.of(stack), stack.getCount(), tx);
            tx.commit();
            return inserted;
        }
    }

    private void consumeBait(int slot) {
        try (Transaction tx = Transaction.openRoot()) {
            inventory.extract(slot, inventory.getResource(slot), 1, tx);
            tx.commit();
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.fishersbox." + tier.getSerializedName() + "_trap");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new TrapMenu(id, inventory, this, data);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        drops();
    }

    public void drops() {
        SimpleContainer container = new SimpleContainer(totalSlots);
        for (int i = 0; i < totalSlots; i++) container.setItem(i, getStack(i));
        Containers.dropContents(level, worldPosition, container);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        inventory.serialize(output);
        output.putInt("progress", progress);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        inventory.deserialize(input);
        progress = input.getIntOr("progress", 0);
    }
}