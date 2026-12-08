package com.misterd.fishersbox.compat.jei;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.data.CatchEntry;
import com.misterd.fishersbox.data.TrapTier;
import com.misterd.fishersbox.data.TrophyType;
import com.misterd.fishersbox.item.FBItems;
import com.misterd.fishersbox.item.custom.TrophyItem;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TrophyCategory implements IRecipeCategory<TrophyRecipe> {
    public static final IRecipeType<TrophyRecipe> TYPE = IRecipeType.create(FishersBox.MODID, "trophy", TrophyRecipe.class);

    private static final int SLOT_SIZE = 18;
    private static final int COLUMNS = 8;
    private static final int ROWS = 2;
    private static final int OUTPUT_X = 28;
    public static final int SLOTS_PER_PAGE = COLUMNS * ROWS - 1;

    private final IDrawable icon;

    public TrophyCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(FBItems.MESSAGE_IN_A_BOTTLE.get());
    }

    @Override
    public IRecipeType<TrophyRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.fishersbox.trophy");
    }

    @Override
    public int getWidth() {
        return OUTPUT_X + COLUMNS * SLOT_SIZE;
    }

    @Override
    public int getHeight() {
        return ROWS * SLOT_SIZE;
    }

    @Nullable
    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, TrophyRecipe recipe, IFocusGroup focuses) {
        TrophyType trophy = recipe.trophy();
        TrophyItem item = FBItems.trophyItem(trophy);

        builder.addInputSlot(1, 1)
                .setStandardSlotBackground()
                .add(item)
                .addRichTooltipCallback((view, tooltip) -> {
                    for (Component line : sourceLines(trophy)) tooltip.add(line);
                });

        builder.addOutputSlot(OUTPUT_X + 1, 1)
                .setStandardSlotBackground()
                .add(new ItemStack(item.getRemainder()))
                .addRichTooltipCallback((view, tooltip) -> tooltip.add(
                        Component.translatable("jei.fishersbox.trophy.returned").withStyle(ChatFormatting.GRAY)));

        List<CatchEntry> contents = recipe.contents();
        for (int i = 0; i < contents.size(); i++) {
            CatchEntry entry = contents.get(i);
            int slot = i + 1;
            int x = OUTPUT_X + 1 + (slot % COLUMNS) * SLOT_SIZE;
            int y = 1 + (slot / COLUMNS) * SLOT_SIZE;
            builder.addOutputSlot(x, y)
                    .setStandardSlotBackground()
                    .add(entry.stack())
                    .addRichTooltipCallback((view, tooltip) -> tooltip.add(
                            Component.translatable("jei.fishersbox.chance", formatChance(entry.chance())).withStyle(ChatFormatting.GOLD)));
        }
    }

    private static List<Component> sourceLines(TrophyType trophy) {
        List<Component> lines = new ArrayList<>();
        if (trophy.isLava()) {
            lines.add(Component.translatable("jei.fishersbox.trophy.lava").withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable("jei.fishersbox.trophy.chance_single",
                    formatChance(TrapTier.NETHERITE.getTrophyChance())).withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(Component.translatable("jei.fishersbox.trophy.water").withStyle(ChatFormatting.AQUA));
            lines.add(Component.translatable("jei.fishersbox.trophy.chance_range",
                    formatChance(TrapTier.WOOD.getTrophyChance()),
                    formatChance(TrapTier.NETHERITE.getTrophyChance())).withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("jei.fishersbox.trophy.treasure").withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }

    private static String formatChance(float chance) {
        float percent = chance * 100.0F;
        return String.format(Locale.ROOT, percent < 1.0F ? "%.2f%%" : "%.1f%%", percent);
    }
}