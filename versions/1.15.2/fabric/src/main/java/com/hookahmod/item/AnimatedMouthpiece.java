package com.hookahmod.item;

import com.hookahmod.HookahMod;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

abstract class AnimatedMouthpiece extends Item {
    protected AnimatedMouthpiece(Properties props) {
        super(props);
        HookahMod.LOGGER.debug("Using synchronized active hand for native mouthpiece animations");
    }

    // LivingEntity already synchronizes the active hand to the owner and tracking clients.
    protected final void triggerMouthpieceAnimation(Level level, Player player, ItemStack stack, String name) {
        HookahMod.LOGGER.debug("Mouthpiece action={} player={} client={}", name, player.getUUID(), level.isClientSide);
    }
}
