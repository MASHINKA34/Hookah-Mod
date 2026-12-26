package com.hookahmod.network;

import com.hookahmod.HookahMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;

/** Common wire order, direction, codecs and validation. Loaders dispatch on the game thread. */
public final class HookahPackets {
    private static final AtomicLong SEQUENCE = new AtomicLong();

    private HookahPackets() {}

    public interface Registrar {
        <T extends CustomPacketPayload> void add(Class<T> payload, CustomPacketPayload.Type<T> id,
                StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, Player> handler);
    }

    public static void toServer(Registrar registrar) {
        registrar.add(ToggleMouthpiecePayload.class, ToggleMouthpiecePayload.TYPE,
                ToggleMouthpiecePayload.STREAM_CODEC, ToggleMouthpiecePayload::handle);
        registrar.add(OpenWornHookahPayload.class, OpenWornHookahPayload.TYPE,
                OpenWornHookahPayload.STREAM_CODEC, OpenWornHookahPayload::handle);
    }

    public static void toClient(Registrar registrar) {
        registrar.add(HookahSyncPayload.class, HookahSyncPayload.TYPE,
                HookahSyncPayload.STREAM_CODEC, HookahSyncPayload::handle);
        registrar.add(WornHookahSyncPayload.class, WornHookahSyncPayload.TYPE,
                WornHookahSyncPayload.STREAM_CODEC, WornHookahSyncPayload::handle);
        registrar.add(IntoxicationSyncPayload.class, IntoxicationSyncPayload.TYPE,
                IntoxicationSyncPayload.STREAM_CODEC, IntoxicationSyncPayload::handle);
        registrar.add(TripEventPayload.class, TripEventPayload.TYPE,
                TripEventPayload.STREAM_CODEC, TripEventPayload::handle);
        registrar.add(HashishTripPayload.class, HashishTripPayload.TYPE,
                HashishTripPayload.STREAM_CODEC, HashishTripPayload::handle);
        registrar.add(VideoTripPayload.class, VideoTripPayload.TYPE,
                VideoTripPayload.STREAM_CODEC, VideoTripPayload::handle);
    }

    public static <T extends CustomPacketPayload> void deliver(T payload, Player player, BiConsumer<T, Player> handler) {
        long id = SEQUENCE.incrementAndGet();
        long start = System.nanoTime();
        if (player == null) {
            HookahMod.LOGGER.warn("Discarded packet after disconnect requestId={} packet={}", id, payload.type().id());
            return;
        }
        HookahMod.LOGGER.debug("Received packet requestId={} player={} packet={} data={}",
                id, player.getUUID(), payload.type().id(), payload);
        try {
            handler.accept(payload, player);
            HookahMod.LOGGER.debug("Handled packet requestId={} durationMs={}", id, (System.nanoTime() - start) / 1_000_000.0);
        } catch (RuntimeException | Error failure) {
            HookahMod.LOGGER.error("Packet handler failed requestId={} player={} packet={} durationMs={}",
                    id, player.getUUID(), payload.type().id(), (System.nanoTime() - start) / 1_000_000.0, failure);
            throw failure;
        }
    }
}
