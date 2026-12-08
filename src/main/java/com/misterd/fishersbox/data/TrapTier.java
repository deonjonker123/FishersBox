package com.misterd.fishersbox.data;

import com.misterd.fishersbox.config.Config;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum TrapTier implements StringRepresentable {
    WOOD("wood", 400, 4, 18, 0.0F, 0.001F, false),
    IRON("iron", 200, 4, 27, 0.0F, 0.005F, false),
    GOLD("gold", 100, 4, 36, 0.05F, 0.01F, false),
    DIAMOND("diamond", 60, 4, 45, 0.05F, 0.015F, false),
    NETHERITE("netherite", 20, 4, 54, 0.05F, 0.02F, true);

    public static final Codec<TrapTier> CODEC = StringRepresentable.fromEnum(TrapTier::values);

    private final String name;
    private final int defaultCatchTicks;
    private final int baitSlots;
    private final int storageSlots;
    private final float baitSaveChance;
    private final float trophyChance;
    private final boolean worksInLava;

    TrapTier(String name, int defaultCatchTicks, int baitSlots, int storageSlots, float baitSaveChance, float trophyChance, boolean worksInLava) {
        this.name = name;
        this.defaultCatchTicks = defaultCatchTicks;
        this.baitSlots = baitSlots;
        this.storageSlots = storageSlots;
        this.baitSaveChance = baitSaveChance;
        this.trophyChance = trophyChance;
        this.worksInLava = worksInLava;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public int getDefaultCatchTicks() {
        return defaultCatchTicks;
    }

    public int getCatchTicks() {
        return Config.getCatchTicks(this);
    }

    public int getBaitSlots() {
        return baitSlots;
    }

    public int getStorageSlots() {
        return storageSlots;
    }

    public int getStorageRows() {
        return storageSlots / 9;
    }

    public float getBaitSaveChance() {
        return baitSaveChance;
    }

    public float getTrophyChance() {
        return trophyChance;
    }

    public boolean worksInLava() {
        return worksInLava;
    }

    public boolean isAtLeast(TrapTier other) {
        return this.ordinal() >= other.ordinal();
    }
}