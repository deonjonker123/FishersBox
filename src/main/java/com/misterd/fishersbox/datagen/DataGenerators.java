package com.misterd.fishersbox.datagen;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.datagen.custom.FBBlockTagProvider;
import com.misterd.fishersbox.datagen.custom.FBLootTableProvider;
import com.misterd.fishersbox.datagen.custom.FBModelProvider;
import com.misterd.fishersbox.datagen.custom.FBRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = FishersBox.MODID)
public class DataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        generator.addProvider(true, new FBLootTableProvider(packOutput, lookupProvider));
        generator.addProvider(true, new FBRecipeProvider.Runner(packOutput, lookupProvider));
        generator.addProvider(true, new FBBlockTagProvider(packOutput, lookupProvider));
        generator.addProvider(true, new FBModelProvider(packOutput));
    }
}