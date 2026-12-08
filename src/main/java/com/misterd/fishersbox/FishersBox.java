package com.misterd.fishersbox;

import com.misterd.fishersbox.block.FBBlocks;
import com.misterd.fishersbox.blockentity.FBBlockEntities;
import com.misterd.fishersbox.component.FBDataComponents;
import com.misterd.fishersbox.config.Config;
import com.misterd.fishersbox.gui.FBMenuTypes;
import com.misterd.fishersbox.gui.custom.TackleBoxScreen;
import com.misterd.fishersbox.gui.custom.TrapScreen;
import com.misterd.fishersbox.item.FBCreativeTab;
import com.misterd.fishersbox.item.FBItems;
import com.misterd.fishersbox.network.FBNetwork;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(FishersBox.MODID)
public class FishersBox {
    public static final String MODID = "fishersbox";

    public FishersBox(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.register(this);

        FBDataComponents.register(modEventBus);
        FBBlocks.register(modEventBus);
        FBBlockEntities.register(modEventBus);
        FBItems.register(modEventBus);
        FBCreativeTab.register(modEventBus);
        FBMenuTypes.register(modEventBus);
        FBNetwork.register(modEventBus);

        Config.register(modContainer);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerScreens(RegisterMenuScreensEvent event) {
            event.register(FBMenuTypes.TRAP_MENU.get(), TrapScreen::new);
            event.register(FBMenuTypes.TACKLE_BOX_MENU.get(), TackleBoxScreen::new);
        }
    }
}