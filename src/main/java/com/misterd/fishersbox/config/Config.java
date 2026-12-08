package com.misterd.fishersbox.config;

import com.misterd.fishersbox.data.TrapTier;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.EnumMap;
import java.util.Map;

public class Config {
    private static final ModConfigSpec.Builder COMMON_BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec COMMON_CONFIG;

    private static final Map<TrapTier, ModConfigSpec.IntValue> CATCH_TICKS = new EnumMap<>(TrapTier.class);
    private static ModConfigSpec.BooleanValue CATCH_PARTICLES;

    static {
        buildTrapConfig();
        buildEffectsConfig();
        COMMON_CONFIG = COMMON_BUILDER.build();
    }

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, COMMON_CONFIG);
    }

    private static void buildTrapConfig() {
        COMMON_BUILDER.comment("Traps - Configure how long each trap tier takes to catch something")
                .push("traps");

        for (TrapTier tier : TrapTier.values()) {
            CATCH_TICKS.put(tier, COMMON_BUILDER
                    .comment(
                            "Ticks between catches for the " + tier.getSerializedName() + " trap (20 ticks = 1 second)",
                            "Default: " + tier.getDefaultCatchTicks() + " (" + tier.getDefaultCatchTicks() / 20 + " seconds)"
                    )
                    .defineInRange(tier.getSerializedName() + "_catch_ticks", tier.getDefaultCatchTicks(), 20, 6000));
        }

        COMMON_BUILDER.pop();
    }

    private static void buildEffectsConfig() {
        COMMON_BUILDER.comment("Effects - Visual feedback when a trap catches something")
                .push("effects");

        CATCH_PARTICLES = COMMON_BUILDER
                .comment("Show bubble (water) or lava particles when a trap catches something", "Default: true")
                .define("catch_particles", true);

        COMMON_BUILDER.pop();
    }

    public static boolean showCatchParticles() {
        return CATCH_PARTICLES.get();
    }

    public static int getCatchTicks(TrapTier tier) {
        return CATCH_TICKS.get(tier).get();
    }
}