package com.hookahmod.event;

import com.hookahmod.HookahMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

// This Fabric API has no post-death or equipment event. The two callbacks below
// run on the server after vanilla processes those changes.
public final class PlayerChanges {
    private PlayerChanges() {}

    public static void changedWorld(ServerPlayer player) {
        HookahMod.LOGGER.debug("Releasing hooks after dimension change player={}", player.getUUID());
        ServerGameplay.release(player, true);
    }

    public static void died(ServerPlayer player) {
        HookahMod.LOGGER.debug("Releasing hookah after death player={}", player.getUUID());
        ServerGameplay.release(player, false);
    }

    public static void changedChest(ServerPlayer player, ItemStack stack) {
        HookahMod.LOGGER.debug("Chest slot changed player={} item={}", player.getUUID(), stack.getItem());
        ServerGameplay.equipment(player, EquipmentSlot.CHEST, stack);
    }
}
