package com.hookahmod.item;

import com.hookahmod.HookahMod;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.PacketDistributor;
import software.bernie.geckolib3.network.GeckoLibNetwork;
import software.bernie.geckolib3.network.ISyncable;

final class AnimationSync {
    private AnimationSync() {}

    static void send(Player player, ISyncable item, int id, int state) {
        HookahMod.LOGGER.debug("Sending animation to tracking players owner={} id={} state={}", player.getUUID(), id, state);
        GeckoLibNetwork.syncAnimation(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), item, id, state);
    }
}
