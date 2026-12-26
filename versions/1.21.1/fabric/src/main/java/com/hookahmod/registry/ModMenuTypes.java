package com.hookahmod.registry;

import com.hookahmod.menu.HookahMenu;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.inventory.MenuType;

import java.util.Optional;
import java.util.function.Supplier;

public final class ModMenuTypes {
    public static final ContentRegistry<MenuType<?>> MENUS = new ContentRegistry<>(Registries.MENU);
    public static final Supplier<MenuType<HookahMenu>> HOOKAH = MENUS.register("hookah",
            () -> new ExtendedScreenHandlerType<HookahMenu, Optional<BlockPos>>((id, inventory, pos) ->
                    pos.isPresent() ? new HookahMenu(id, inventory, pos.get())
                            : new HookahMenu(id, inventory, inventory.player.getUUID()),
                    ByteBufCodecs.optional(BlockPos.STREAM_CODEC)));

    private ModMenuTypes() {}
}
