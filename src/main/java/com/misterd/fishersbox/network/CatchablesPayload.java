package com.misterd.fishersbox.network;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.data.BaitType;
import com.misterd.fishersbox.data.CatchEntry;
import com.misterd.fishersbox.data.CatchableCache;
import com.misterd.fishersbox.data.TrophyType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record CatchablesPayload(Map<BaitType, List<CatchEntry>> catches, Map<TrophyType, List<CatchEntry>> trophies) implements CustomPacketPayload {
    public static final Type<CatchablesPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(FishersBox.MODID, "catchables")
    );

    private static final StreamCodec<RegistryFriendlyByteBuf, BaitType> BAIT_CODEC =
            ByteBufCodecs.idMapper(index -> BaitType.values()[index], BaitType::ordinal).cast();

    private static final StreamCodec<RegistryFriendlyByteBuf, TrophyType> TROPHY_CODEC =
            ByteBufCodecs.idMapper(index -> TrophyType.values()[index], TrophyType::ordinal).cast();

    public static final StreamCodec<RegistryFriendlyByteBuf, CatchablesPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.<RegistryFriendlyByteBuf, BaitType, List<CatchEntry>, Map<BaitType, List<CatchEntry>>>map(
                    HashMap::new,
                    BAIT_CODEC,
                    CatchEntry.STREAM_CODEC.apply(ByteBufCodecs.list())
            ), CatchablesPayload::catches,
            ByteBufCodecs.<RegistryFriendlyByteBuf, TrophyType, List<CatchEntry>, Map<TrophyType, List<CatchEntry>>>map(
                    HashMap::new,
                    TROPHY_CODEC,
                    CatchEntry.STREAM_CODEC.apply(ByteBufCodecs.list())
            ), CatchablesPayload::trophies,
            CatchablesPayload::new
    );

    @Override
    public Type<CatchablesPayload> type() {
        return TYPE;
    }

    public static void handle(CatchablesPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> CatchableCache.set(payload.catches(), payload.trophies()));
    }
}