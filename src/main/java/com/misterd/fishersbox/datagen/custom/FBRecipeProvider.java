package com.misterd.fishersbox.datagen.custom;

import com.misterd.fishersbox.item.FBItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.concurrent.CompletableFuture;

public class FBRecipeProvider extends RecipeProvider {
    public FBRecipeProvider(HolderLookup.Provider provider, RecipeOutput recipeOutput) {
        super(provider, recipeOutput);
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> provider) {
            super(packOutput, provider);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider provider, RecipeOutput recipeOutput) {
            return new FBRecipeProvider(provider, recipeOutput);
        }

        @Override
        public String getName() {
            return "Fisher's Box Recipes";
        }
    }

    @Override
    protected void buildRecipes() {
        shaped(RecipeCategory.MISC, FBItems.WOOD_TRAP.get())
                .pattern("PSP")
                .pattern("SSS")
                .pattern("PSP")
                .define('P', Items.STICK)
                .define('S', Items.STRING)
                .unlockedBy("has_string", has(Items.STRING))
                .save(output);

        shaped(RecipeCategory.TOOLS, FBItems.TACKLE_BOX.get())
                .pattern("SIS")
                .pattern("LCL")
                .pattern("LLL")
                .define('S', Items.STRING)
                .define('I', Items.IRON_INGOT)
                .define('L', Items.LEATHER)
                .define('C', Items.CHEST)
                .unlockedBy("has_basic_bait", has(FBItems.BASIC_BAIT.get()))
                .save(output);

        trapUpgrade(FBItems.WOOD_TRAP.get(), Items.IRON_INGOT, FBItems.IRON_TRAP.get());
        trapUpgrade(FBItems.IRON_TRAP.get(), Items.GOLD_INGOT, FBItems.GOLD_TRAP.get());
        trapUpgrade(FBItems.GOLD_TRAP.get(), Items.DIAMOND, FBItems.DIAMOND_TRAP.get());

        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                        Ingredient.of(FBItems.DIAMOND_TRAP.get()),
                        tag(ItemTags.NETHERITE_TOOL_MATERIALS),
                        RecipeCategory.MISC,
                        FBItems.NETHERITE_TRAP.get())
                .unlocks("has_netherite_ingot", has(ItemTags.NETHERITE_TOOL_MATERIALS))
                .save(output, "fishersbox:netherite_trap_smithing");

        shapeless(RecipeCategory.MISC, FBItems.BASIC_BAIT.get(), 4)
                .requires(ItemTags.CHICKEN_FOOD)
                .requires(Items.ROTTEN_FLESH)
                .unlockedBy("has_rotten_flesh", has(Items.ROTTEN_FLESH))
                .save(output);

        shapeless(RecipeCategory.MISC, FBItems.FISH_BAIT.get(), 4)
                .requires(ItemTags.FISHES)
                .requires(ItemTags.CHICKEN_FOOD)
                .requires(FBItems.BASIC_BAIT.get())
                .unlockedBy("has_fish", has(ItemTags.FISHES))
                .save(output);

        shapeless(RecipeCategory.MISC, FBItems.JUNK_BAIT.get(), 4)
                .requires(Items.ROTTEN_FLESH)
                .requires(Items.BONE_MEAL)
                .requires(FBItems.BASIC_BAIT.get())
                .unlockedBy("has_rotten_flesh", has(Items.ROTTEN_FLESH))
                .save(output);

        shapeless(RecipeCategory.MISC, FBItems.TREASURE_BAIT.get(), 2)
                .requires(Items.GOLD_NUGGET)
                .requires(Items.PRISMARINE_CRYSTALS)
                .requires(FBItems.BASIC_BAIT.get())
                .unlockedBy("has_prismarine_crystals", has(Items.PRISMARINE_CRYSTALS))
                .save(output);

        shapeless(RecipeCategory.MISC, FBItems.MAGMA_BAIT.get(), 2)
                .requires(Items.MAGMA_CREAM)
                .requires(Items.BLAZE_POWDER)
                .requires(FBItems.BASIC_BAIT.get())
                .unlockedBy("has_magma_cream", has(Items.MAGMA_CREAM))
                .save(output);
    }

    private void trapUpgrade(Item previous, Item material, Item result) {
        shaped(RecipeCategory.MISC, result)
                .pattern("MSM")
                .pattern("STS")
                .pattern("MSM")
                .define('M', material)
                .define('T', previous)
                .define('S', Items.STICK)
                .unlockedBy("has_" + getItemName(previous), has(previous))
                .save(output);
    }
}