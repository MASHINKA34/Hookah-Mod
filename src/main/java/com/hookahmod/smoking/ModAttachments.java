package com.hookahmod.smoking;

import com.hookahmod.HookahMod;
import net.minecraft.world.entity.player.Player;
import com.mojang.serialization.Codec;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, HookahMod.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Float>> INTOXICATION = ATTACHMENTS.register(
            "intoxication",
            () -> AttachmentType.builder(() -> 0.0f).serialize(Codec.FLOAT, value -> value > 0.0f).build()
    );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> TRIP_LOCK = ATTACHMENTS.register(
            "trip_lock",
            () -> AttachmentType.builder(() -> Boolean.FALSE).serialize(Codec.BOOL, value -> value).build()
    );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> ABYSS_TRIP_TICKS = ATTACHMENTS.register(
            "abyss_trip_ticks",
            () -> AttachmentType.builder(() -> 0).serialize(Codec.intRange(0, 36), value -> value > 0).build()
    );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> LAST_EXHALE_TICK = ATTACHMENTS.register(
            "last_exhale_tick",
            () -> AttachmentType.builder(() -> Long.MIN_VALUE).build()
    );

    public static float intoxication(Player player) {
        return player.getData(INTOXICATION.get());
    }

    public static void intoxication(Player player, float value) {
        HookahMod.LOGGER.debug("Setting intoxication player={} value={}", player.getUUID(), value);
        player.setData(INTOXICATION.get(), value);
    }

    public static boolean tripLock(Player player) {
        return player.getData(TRIP_LOCK.get());
    }

    public static void tripLock(Player player, boolean value) {
        HookahMod.LOGGER.debug("Setting tripLock player={} value={}", player.getUUID(), value);
        player.setData(TRIP_LOCK.get(), value);
    }

    public static int abyssTicks(Player player) {
        return player.getData(ABYSS_TRIP_TICKS.get());
    }

    public static void abyssTicks(Player player, int value) {
        HookahMod.LOGGER.debug("Setting abyssTicks player={} value={}", player.getUUID(), value);
        player.setData(ABYSS_TRIP_TICKS.get(), value);
    }

    public static long lastExhale(Player player) {
        return player.getData(LAST_EXHALE_TICK.get());
    }

    public static void lastExhale(Player player, long value) {
        HookahMod.LOGGER.debug("Setting lastExhale player={} value={}", player.getUUID(), value);
        player.setData(LAST_EXHALE_TICK.get(), value);
    }

    private ModAttachments() {}
}
