package com.misterd.fishersbox.compat.jei;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.data.BaitType;
import com.misterd.fishersbox.data.CatchEntry;
import com.misterd.fishersbox.data.TrapTier;
import com.misterd.fishersbox.item.FBItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

public class TrapCatchCategory implements IRecipeCategory<TrapCatchRecipe> {
    public static final IRecipeType<TrapCatchRecipe> TYPE = IRecipeType.create(FishersBox.MODID, "trap_catch", TrapCatchRecipe.class);

    private static final int SLOT_SIZE = 18;
    private static final int COLUMNS = 8;
    private static final int ROWS = 4;
    private static final int OUTPUT_X = 28;
    public static final int SLOTS_PER_PAGE = COLUMNS * ROWS;

    private final IDrawable icon;

    public TrapCatchCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(FBItems.WOOD_TRAP.get());
    }

    @Override
    public IRecipeType<TrapCatchRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.fishersbox.trap_catch");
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
    public void setRecipe(IRecipeLayoutBuilder builder, TrapCatchRecipe recipe, IFocusGroup focuses) {
        BaitType bait = recipe.bait();
        builder.addInputSlot(1, 1)
                .setStandardSlotBackground()
                .add(baitItem(bait))
                .addRichTooltipCallback((view, tooltip) -> {
                    for (Component line : requirements(bait)) tooltip.add(line);
                });

        List<CatchEntry> catches = recipe.catches();
        for (int i = 0; i < catches.size(); i++) {
            CatchEntry entry = catches.get(i);
            int x = OUTPUT_X + 1 + (i % COLUMNS) * SLOT_SIZE;
            int y = 1 + (i / COLUMNS) * SLOT_SIZE;
            builder.addOutputSlot(x, y)
                    .setStandardSlotBackground()
                    .add(entry.stack())
                    .addRichTooltipCallback((view, tooltip) -> tooltip.add(
                            Component.translatable("jei.fishersbox.chance", formatChance(entry.chance())).withStyle(ChatFormatting.GOLD)));
        }
    }

    private static Item baitItem(BaitType bait) {
        return switch (bait) {
            case BASIC -> FBItems.BASIC_BAIT.get();
            case FISH -> FBItems.FISH_BAIT.get();
            case JUNK -> FBItems.JUNK_BAIT.get();
            case TREASURE -> FBItems.TREASURE_BAIT.get();
            case MAGMA -> FBItems.MAGMA_BAIT.get();
        };
    }

    private static List<Component> requirements(BaitType bait) {
        if (bait.isLava()) {
            return List.of(Component.translatable("tooltip.fishersbox.bait.lava_only").withStyle(ChatFormatting.GOLD));
        }
        if (bait.getMinTier() != TrapTier.WOOD) {
            return List.of(Component.translatable("tooltip.fishersbox.bait.min_tier",
                    Component.translatable("tier.fishersbox." + bait.getMinTier().getSerializedName())).withStyle(ChatFormatting.GOLD));
        }
        return List.of();
    }

    private static String formatChance(float chance) {
        float percent = chance * 100.0F;
        return String.format(Locale.ROOT, percent < 1.0F ? "%.2f%%" : "%.1f%%", percent);
    }
}