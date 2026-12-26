package com.hookahmod.registry;

import com.hookahmod.menu.HookahMenu;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;

import java.util.function.Supplier;

public final class ModMenuTypes {
    public static final ContentRegistry<MenuType<?>> MENUS = new ContentRegistry<>(Registries.MENU);
    public static final Supplier<MenuType<HookahMenu>> HOOKAH = MENUS.register("hookah",
            () -> new ExtendedScreenHandlerType<>((id, inventory, buf) ->
                    buf.readBoolean() ? new HookahMenu(id, inventory, buf.readBlockPos())
                            : new HookahMenu(id, inventory, inventory.player.getUUID())));

    private ModMenuTypes() {}
}
