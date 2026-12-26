package com.hookahmod.event;

import com.hookahmod.HookahMod;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.server.level.ServerPlayer;

final class PlayerChanges {
    private PlayerChanges() {}

    static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, cause) -> {
            if (entity instanceof ServerPlayer player) ServerGameplay.release(player, false);
        });
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, before, after) ->
                ServerGameplay.release(player, true));
        ServerEntityEvents.EQUIPMENT_CHANGE.register((entity, slot, before, after) -> {
            if (entity instanceof ServerPlayer player) ServerGameplay.equipment(player, slot, after);
        });
        HookahMod.LOGGER.debug("Registered Fabric death, dimension and equipment events");
    }
}
