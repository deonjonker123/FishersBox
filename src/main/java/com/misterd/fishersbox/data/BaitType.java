package com.misterd.fishersbox.data;

import com.misterd.fishersbox.FishersBox;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.storage.loot.LootTable;

public enum BaitType implements StringRepresentable {
    BASIC("basic", TrapTier.WOOD, false),
    FISH("fish", TrapTier.WOOD, false),
    JUNK("junk", TrapTier.WOOD, false),
    TREASURE("treasure", TrapTier.GOLD, false),
    MAGMA("magma", TrapTier.NETHERITE, true);

    public static final Codec<BaitType> CODEC = StringRepresentable.fromEnum(BaitType::values);

    private final String name;
    private final TrapTier minTier;
    private final boolean lava;
    private final ResourceKey<LootTable> lootTable;

    BaitType(String name, TrapTier minTier, boolean lava) {
        this.name = name;
        this.minTier = minTier;
        this.lava = lava;
        this.lootTable = ResourceKey.create(Registries.LOOT_TABLE,
                Identifier.fromNamespaceAndPath(FishersBox.MODID, "gameplay/trap/" + name));
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public TrapTier getMinTier() {
        return minTier;
    }

    public boolean isLava() {
        return lava;
    }

    public ResourceKey<LootTable> getLootTable() {
        return lootTable;
    }

    public boolean canUseIn(TrapTier tier, boolean inLava) {
        return tier.isAtLeast(minTier) && lava == inLava;
    }
}