package com.hookahmod.smoking;

import com.hookahmod.HookahMod;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.player.Player;

public final class ModAttachments {
    private static final AttachmentType<Float> INTOXICATION =
            AttachmentRegistry.createPersistent(HookahMod.id("intoxication"), Codec.FLOAT);
    private static final AttachmentType<Boolean> TRIP_LOCK =
            AttachmentRegistry.createPersistent(HookahMod.id("trip_lock"), Codec.BOOL);
    private static final AttachmentType<Integer> ABYSS_TRIP_TICKS =
            AttachmentRegistry.createPersistent(HookahMod.id("abyss_trip_ticks"), Codec.intRange(0, 36));
    private static final AttachmentType<Long> LAST_EXHALE_TICK =
            AttachmentRegistry.create(HookahMod.id("last_exhale_tick"));

    public static void register() {
        HookahMod.LOGGER.debug("Registered Fabric player attachments persistent=3 transient=1");
    }

    public static float intoxication(Player player) {
        return player.getAttachedOrElse(INTOXICATION, 0.0F);
    }

    public static void intoxication(Player player, float value) {
        HookahMod.LOGGER.debug("Setting intoxication player={} value={}", player.getUUID(), value);
        player.setAttached(INTOXICATION, value);
    }

    public static boolean tripLock(Player player) {
        return player.getAttachedOrElse(TRIP_LOCK, false);
    }

    public static void tripLock(Player player, boolean value) {
        HookahMod.LOGGER.debug("Setting tripLock player={} value={}", player.getUUID(), value);
        player.setAttached(TRIP_LOCK, value);
    }

    public static int abyssTicks(Player player) {
        return player.getAttachedOrElse(ABYSS_TRIP_TICKS, 0);
    }

    public static void abyssTicks(Player player, int value) {
        HookahMod.LOGGER.debug("Setting abyssTicks player={} value={}", player.getUUID(), value);
        player.setAttached(ABYSS_TRIP_TICKS, value);
    }

    public static long lastExhale(Player player) {
        return player.getAttachedOrElse(LAST_EXHALE_TICK, Long.MIN_VALUE);
    }

    public static void lastExhale(Player player, long value) {
        HookahMod.LOGGER.debug("Setting lastExhale player={} value={}", player.getUUID(), value);
        player.setAttached(LAST_EXHALE_TICK, value);
    }

    private ModAttachments() {}
}
