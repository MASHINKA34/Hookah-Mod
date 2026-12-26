package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import com.hookahmod.menu.HookahMenu;
import net.fabricmc.fabric.api.container.ContainerProviderRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;

import java.util.Objects;
import java.util.function.Supplier;

public final class ModMenuTypes {
    public static final ResourceLocation KEY = HookahMod.id("hookah");
    private static MenuType<HookahMenu> menu;
    public static final Supplier<MenuType<HookahMenu>> HOOKAH =
            () -> Objects.requireNonNull(menu, "Hookah menu requested before Fabric registration");

    private ModMenuTypes() {}

    public static void register() {
        menu = Registry.register(Registry.MENU, KEY, new MenuType<HookahMenu>(
                (id, inventory) -> new HookahMenu(id, inventory, inventory.player.getUUID())));
        ContainerProviderRegistry.INSTANCE.registerFactory(KEY, (id, key, player, data) -> {
            boolean placed = data.readBoolean();
            HookahMod.LOGGER.debug("Opening legacy hookah id={} placed={} player={}", id, placed, player.getUUID());
            return placed ? new HookahMenu(id, player.inventory, data.readBlockPos())
                    : new HookahMenu(id, player.inventory, player.getUUID());
        });
        HookahMod.LOGGER.debug("Registered Fabric container id={}", KEY);
    }
}
