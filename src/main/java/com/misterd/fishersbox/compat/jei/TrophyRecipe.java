package com.misterd.fishersbox.compat.jei;

import com.misterd.fishersbox.data.CatchEntry;
import com.misterd.fishersbox.data.CatchableCache;
import com.misterd.fishersbox.data.TrophyType;

import java.util.ArrayList;
import java.util.List;

public record TrophyRecipe(TrophyType trophy, List<CatchEntry> contents) {
    public static List<TrophyRecipe> fromCache() {
        List<TrophyRecipe> recipes = new ArrayList<>();
        for (TrophyType trophy : TrophyType.values()) {
            List<CatchEntry> contents = CatchableCache.getTrophy(trophy);
            for (int start = 0; start < contents.size(); start += TrophyCategory.SLOTS_PER_PAGE) {
                int end = Math.min(start + TrophyCategory.SLOTS_PER_PAGE, contents.size());
                recipes.add(new TrophyRecipe(trophy, contents.subList(start, end)));
            }
        }
        return recipes;
    }
}