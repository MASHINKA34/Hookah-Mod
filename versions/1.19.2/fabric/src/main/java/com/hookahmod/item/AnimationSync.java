package com.hookahmod.item;

import com.hookahmod.HookahMod;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.world.entity.player.Player;
import software.bernie.geckolib3.network.GeckoLibNetwork;
import software.bernie.geckolib3.network.ISyncable;

final class AnimationSync {
    private AnimationSync() {}

    static void send(Player player, ISyncable item, int id, int state) {
        var viewers = PlayerLookup.tracking(player);
        HookahMod.LOGGER.debug("Sending animation owner={} id={} state={} viewers={}", player.getUUID(), id, state, viewers.size());
        GeckoLibNetwork.syncAnimation(player, item, id, state);
        for (var viewer : viewers) {
            if (viewer != player) GeckoLibNetwork.syncAnimation(viewer, item, id, state);
        }
    }
}
