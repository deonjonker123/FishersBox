package com.misterd.fishersbox.datagen.custom;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.WritableRegistry;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContextSource;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class FBLootTableProvider extends LootTableProvider {
    public FBLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Set.of(), List.of(
                new SubProviderEntry(FBBlockLootProvider::new, LootContextParamSets.BLOCK),
                new SubProviderEntry(FBTrapLootProvider::new, LootContextParamSets.FISHING),
                new SubProviderEntry(FBTrophyLootProvider::new, LootContextParamSets.CHEST)
        ), registries);
    }

    @Override
    protected void validate(WritableRegistry<LootTable> tables, ValidationContextSource validationContext, ProblemReporter.Collector problems) {
        tables.listElements()
                .filter(holder -> !holder.key().identifier().getPath().startsWith("gameplay/trap/"))
                .forEach(holder -> holder.value().validate(validationContext.context(holder.value().getParamSet())
                        .enterElement(new ProblemReporter.RootElementPathElement(holder.key()), holder.key())));
    }
}