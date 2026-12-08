package com.misterd.fishersbox.compat.jei;

import com.misterd.fishersbox.data.BaitType;
import com.misterd.fishersbox.data.CatchEntry;
import com.misterd.fishersbox.data.CatchableCache;

import java.util.ArrayList;
import java.util.List;

public record TrapCatchRecipe(BaitType bait, List<CatchEntry> catches) {
    public static List<TrapCatchRecipe> fromCache() {
        List<TrapCatchRecipe> recipes = new ArrayList<>();
        for (BaitType bait : BaitType.values()) {
            List<CatchEntry> catches = CatchableCache.get(bait);
            for (int start = 0; start < catches.size(); start += TrapCatchCategory.SLOTS_PER_PAGE) {
                int end = Math.min(start + TrapCatchCategory.SLOTS_PER_PAGE, catches.size());
                recipes.add(new TrapCatchRecipe(bait, catches.subList(start, end)));
            }
        }
        return recipes;
    }
}