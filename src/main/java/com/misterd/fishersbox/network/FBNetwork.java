package com.misterd.fishersbox.network;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.data.CatchableResolver;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class FBNetwork {
    public static void register(IEventBus eventBus) {
        eventBus.addListener(FBNetwork::registerPayloads);
        NeoForge.EVENT_BUS.addListener(FBNetwork::onDatapackSync);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(FishersBox.MODID);

        registrar.playToClient(
                CatchablesPayload.TYPE,
                CatchablesPayload.STREAM_CODEC,
                CatchablesPayload::handle
        );
    }

    private static void onDatapackSync(OnDatapackSyncEvent event) {
        MinecraftServer server = event.getPlayerList().getServer();
        CatchablesPayload payload = new CatchablesPayload(CatchableResolver.resolve(server), CatchableResolver.resolveTrophies(server));
        event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, payload));
    }
}