package com.hookahmod.smoking;

import com.hookahmod.HookahMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/** Persistent data belongs to each player instance. The last exhale tick is session-only. */
public final class ModAttachments {
    public interface Holder {
        ModAttachments hookahmod$data();
    }

    private float intoxication;
    private boolean tripLock;
    private int abyssTicks;
    private long lastExhale = Long.MIN_VALUE;

    public static void register() {
        HookahMod.LOGGER.debug("Registered Fabric player data persistent=3 transient=1");
    }

    public static ModAttachments of(Player player) {
        return ((Holder) player).hookahmod$data();
    }

    public void read(CompoundTag root) {
        CompoundTag data = root.getCompound(HookahMod.MOD_ID);
        intoxication = data.getFloat("intoxication");
        tripLock = data.getBoolean("trip_lock");
        abyssTicks = net.minecraft.util.Mth.clamp(data.getInt("abyss_trip_ticks"), 0, 36);
        lastExhale = Long.MIN_VALUE;
        HookahMod.LOGGER.debug("Read player hookah data intoxication={} tripLock={} abyssTicks={}", intoxication, tripLock, abyssTicks);
    }

    public void write(CompoundTag root) {
        CompoundTag data = new CompoundTag();
        data.putFloat("intoxication", intoxication);
        data.putBoolean("trip_lock", tripLock);
        data.putInt("abyss_trip_ticks", abyssTicks);
        root.put(HookahMod.MOD_ID, data);
        HookahMod.LOGGER.debug("Saved player hookah data intoxication={} tripLock={} abyssTicks={}", intoxication, tripLock, abyssTicks);
    }

    public static float intoxication(Player player) {
        return of(player).intoxication;
    }

    public static void intoxication(Player player, float value) {
        HookahMod.LOGGER.debug("Setting intoxication player={} value={}", player.getUUID(), value);
        of(player).intoxication = value;
    }

    public static boolean tripLock(Player player) {
        return of(player).tripLock;
    }

    public static void tripLock(Player player, boolean value) {
        HookahMod.LOGGER.debug("Setting tripLock player={} value={}", player.getUUID(), value);
        of(player).tripLock = value;
    }

    public static int abyssTicks(Player player) {
        return of(player).abyssTicks;
    }

    public static void abyssTicks(Player player, int value) {
        HookahMod.LOGGER.debug("Setting abyssTicks player={} value={}", player.getUUID(), value);
        of(player).abyssTicks = value;
    }

    public static long lastExhale(Player player) {
        return of(player).lastExhale;
    }

    public static void lastExhale(Player player, long value) {
        HookahMod.LOGGER.debug("Setting lastExhale player={} value={}", player.getUUID(), value);
        of(player).lastExhale = value;
    }

    public ModAttachments() {}
}
