package com.hookahmod.smoking;

import com.hookahmod.HookahMod;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

/** Forge persists these fields with the entity. The cooldown is scoped to the current session. */
public final class ModAttachments {
    private static final String INTOXICATION = "hookahmod:intoxication";
    private static final String TRIP_LOCK = "hookahmod:trip_lock";
    private static final String ABYSS_TICKS = "hookahmod:abyss_trip_ticks";
    private static final Map<Player, Long> EXHALES = new WeakHashMap<>();

    private ModAttachments() {}

    public static float intoxication(Player player) { return player.getPersistentData().getFloat(INTOXICATION); }
    public static boolean tripLock(Player player) { return player.getPersistentData().getBoolean(TRIP_LOCK); }
    public static int abyssTicks(Player player) { return Math.clamp(player.getPersistentData().getInt(ABYSS_TICKS), 0, 36); }
    public static long lastExhale(Player player) { return EXHALES.getOrDefault(player, Long.MIN_VALUE); }

    public static void intoxication(Player player, float value) {
        HookahMod.LOGGER.debug("Setting intoxication player={} value={}", player.getUUID(), value);
        player.getPersistentData().putFloat(INTOXICATION, value);
    }

    public static void tripLock(Player player, boolean value) {
        HookahMod.LOGGER.debug("Setting trip lock player={} locked={}", player.getUUID(), value);
        player.getPersistentData().putBoolean(TRIP_LOCK, value);
    }

    public static void abyssTicks(Player player, int value) {
        HookahMod.LOGGER.debug("Setting abyss ticks player={} ticks={}", player.getUUID(), value);
        player.getPersistentData().putInt(ABYSS_TICKS, value);
    }

    public static void lastExhale(Player player, long tick) {
        HookahMod.LOGGER.debug("Recorded exhale player={} tick={}", player.getUUID(), tick);
        EXHALES.put(player, tick);
    }
}
