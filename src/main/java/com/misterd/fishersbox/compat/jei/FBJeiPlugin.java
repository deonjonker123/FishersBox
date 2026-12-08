package com.misterd.fishersbox.compat.jei;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.data.CatchableCache;
import com.misterd.fishersbox.item.FBItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@JeiPlugin
public class FBJeiPlugin implements IModPlugin {
    private static final Identifier UID = Identifier.fromNamespaceAndPath(FishersBox.MODID, "jei_plugin");

    @Nullable
    private IJeiRuntime runtime;
    private List<TrapCatchRecipe> shown = List.of();
    private List<TrophyRecipe> shownTrophies = List.of();
    private int shownVersion = -1;

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new TrapCatchCategory(registration.getJeiHelpers().getGuiHelper()),
                new TrophyCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        shown = TrapCatchRecipe.fromCache();
        shownTrophies = TrophyRecipe.fromCache();
        shownVersion = CatchableCache.getVersion();
        registration.addRecipes(TrapCatchCategory.TYPE, shown);
        registration.addRecipes(TrophyCategory.TYPE, shownTrophies);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(TrapCatchCategory.TYPE,
                FBItems.WOOD_TRAP.get(),
                FBItems.IRON_TRAP.get(),
                FBItems.GOLD_TRAP.get(),
                FBItems.DIAMOND_TRAP.get(),
                FBItems.NETHERITE_TRAP.get());
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
        CatchableCache.setListener(this::refresh);
        refresh();
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
        CatchableCache.clearListener();
    }

    private void refresh() {
        if (runtime == null || shownVersion == CatchableCache.getVersion()) return;
        IRecipeManager recipeManager = runtime.getRecipeManager();
        if (!shown.isEmpty()) recipeManager.hideRecipes(TrapCatchCategory.TYPE, shown);
        if (!shownTrophies.isEmpty()) recipeManager.hideRecipes(TrophyCategory.TYPE, shownTrophies);
        shown = TrapCatchRecipe.fromCache();
        shownTrophies = TrophyRecipe.fromCache();
        shownVersion = CatchableCache.getVersion();
        if (!shown.isEmpty()) recipeManager.addRecipes(TrapCatchCategory.TYPE, shown);
        if (!shownTrophies.isEmpty()) recipeManager.addRecipes(TrophyCategory.TYPE, shownTrophies);
    }
}