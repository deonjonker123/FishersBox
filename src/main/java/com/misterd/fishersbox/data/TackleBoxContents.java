package com.misterd.fishersbox.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public record TackleBoxContents(Map<BaitType, Integer> counts, BaitType selected) {
    public static final int CAPACITY = 512;
    public static final TackleBoxContents EMPTY = new TackleBoxContents(Map.of(), BaitType.BASIC);

    private static final StreamCodec<ByteBuf, BaitType> BAIT_STREAM_CODEC =
            ByteBufCodecs.idMapper(index -> BaitType.values()[index], BaitType::ordinal);

    public static final Codec<TackleBoxContents> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(BaitType.CODEC, Codec.intRange(0, CAPACITY)).optionalFieldOf("counts", Map.of()).forGetter(TackleBoxContents::counts),
            BaitType.CODEC.optionalFieldOf("selected", BaitType.BASIC).forGetter(TackleBoxContents::selected)
    ).apply(instance, TackleBoxContents::new));

    public static final StreamCodec<ByteBuf, TackleBoxContents> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.<ByteBuf, BaitType, Integer, Map<BaitType, Integer>>map(HashMap::new, BAIT_STREAM_CODEC, ByteBufCodecs.VAR_INT), TackleBoxContents::counts,
            BAIT_STREAM_CODEC, TackleBoxContents::selected,
            TackleBoxContents::new
    );

    public TackleBoxContents {
        Map<BaitType, Integer> cleaned = new EnumMap<>(BaitType.class);
        counts.forEach((type, count) -> {
            if (count > 0) cleaned.put(type, Math.min(count, CAPACITY));
        });
        counts = Map.copyOf(cleaned);
    }

    public int count(BaitType type) {
        return counts.getOrDefault(type, 0);
    }

    public int space(BaitType type) {
        return CAPACITY - count(type);
    }

    public TackleBoxContents withCount(BaitType type, int count) {
        Map<BaitType, Integer> updated = new EnumMap<>(BaitType.class);
        updated.putAll(counts);
        updated.put(type, count);
        return new TackleBoxContents(updated, selected);
    }

    public TackleBoxContents withCounts(Map<BaitType, Integer> newCounts) {
        return new TackleBoxContents(newCounts, selected);
    }

    public TackleBoxContents cycleSelected() {
        BaitType[] values = BaitType.values();
        return new TackleBoxContents(counts, values[(selected.ordinal() + 1) % values.length]);
    }
}