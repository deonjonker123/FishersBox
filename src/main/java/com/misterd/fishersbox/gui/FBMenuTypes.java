package com.misterd.fishersbox.gui;

import com.misterd.fishersbox.FishersBox;
import com.misterd.fishersbox.gui.custom.TackleBoxMenu;
import com.misterd.fishersbox.gui.custom.TrapMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class FBMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, FishersBox.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<TrapMenu>> TRAP_MENU =
            MENUS.register("trap_menu", () -> IMenuTypeExtension.create(TrapMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<TackleBoxMenu>> TACKLE_BOX_MENU =
            MENUS.register("tackle_box_menu", () -> IMenuTypeExtension.create(TackleBoxMenu::new));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}