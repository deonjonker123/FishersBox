package com.misterd.fishersbox.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.function.Consumer;

public class TrophyItem extends Item {
    private final ResourceKey<LootTable> lootTable;
    private final ItemLike remainder;

    public TrophyItem(ResourceKey<LootTable> lootTable, ItemLike remainder, Properties properties) {
        super(properties);
        this.lootTable = lootTable;
        this.remainder = remainder;
    }

    public ResourceKey<LootTable> getLootTable() {
        return lootTable;
    }

    public ItemLike getRemainder() {
        return remainder;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;

        ItemStack stack = player.getItemInHand(hand);
        LootTable table = serverLevel.getServer().reloadableRegistries().getLootTable(lootTable);
        LootParams params = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, player.position())
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .withLuck(player.getLuck())
                .create(LootContextParamSets.CHEST);

        stack.consume(1, player);
        for (ItemStack loot : table.getRandomItems(params)) {
            give(player, loot);
        }
        give(player, new ItemStack(remainder));
        return InteractionResult.SUCCESS;
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> adder, TooltipFlag flag) {
        adder.accept(Component.translatable("tooltip.fishersbox.trophy.open").withStyle(ChatFormatting.GRAY));
    }
}