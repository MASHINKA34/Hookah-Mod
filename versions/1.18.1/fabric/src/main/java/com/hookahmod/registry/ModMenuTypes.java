package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import com.hookahmod.menu.HookahMenu;
import net.fabricmc.fabric.api.screenhandler.v1.ScreenHandlerRegistry;
import net.minecraft.world.inventory.MenuType;

import java.util.Objects;
import java.util.function.Supplier;

public final class ModMenuTypes {
    private static MenuType<HookahMenu> menu;
    public static final Supplier<MenuType<HookahMenu>> HOOKAH =
            () -> Objects.requireNonNull(menu, "Hookah menu requested before Fabric registration");

    private ModMenuTypes() {}

    public static void register() {
        var key = HookahMod.id("hookah");
        HookahMod.LOGGER.debug("Registering extended Fabric menu id={}", key);
        menu = ScreenHandlerRegistry.registerExtended(key, (id, inventory, buf) -> {
            boolean placed = buf.readBoolean();
            HookahMod.LOGGER.debug("Opening hookah menu id={} placed={} player={}", id, placed, inventory.player.getUUID());
            return placed ? new HookahMenu(id, inventory, buf.readBlockPos())
                    : new HookahMenu(id, inventory, inventory.player.getUUID());
        });
        HookahMod.LOGGER.debug("Registered extended Fabric menu id={}", key);
    }
}
