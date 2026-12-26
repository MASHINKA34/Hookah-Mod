package com.hookahmod.network;

import com.hookahmod.HookahMod;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

public final class NetworkHandler {
    private static final Map<HookahPayload.Type<?>, BiConsumer<FriendlyByteBuf, HookahPayload>> WRITERS = new HashMap<>();

    private NetworkHandler() {}

    public static void register() {
        HookahPackets.toServer(new Binding(true));
        HookahPackets.toClient(new Binding(false));
        HookahMod.LOGGER.info("Registered Fabric payloads and server receivers");
    }

    private record Binding(boolean server) implements HookahPackets.Registrar {
        @Override public <T extends HookahPayload> void add(Class<T> payload, HookahPayload.Type<T> id,
                PacketCodec<T> codec, BiConsumer<T, Player> handler) {
            HookahMod.LOGGER.debug("Registering Fabric packet={} toServer={}", id.id(), server);
            if (WRITERS.putIfAbsent(id, (buf, packet) -> codec.encode(buf, payload.cast(packet))) != null) {
                throw new IllegalStateException("Duplicate packet " + id.id());
            }
            if (server && !ServerPlayNetworking.registerGlobalReceiver(id.id(), (game, player, listener, buf, reply) -> {
                T packet = codec.decode(buf);
                game.execute(() -> HookahPackets.deliver(packet, player, handler));
            })) {
                throw new IllegalStateException("Duplicate server handler for " + id.id());
            }
        }
    }

    public static final class Client implements HookahPackets.Registrar {
        @Override public <T extends HookahPayload> void add(Class<T> payload, HookahPayload.Type<T> id,
                PacketCodec<T> codec, BiConsumer<T, Player> handler) {
            HookahMod.LOGGER.debug("Registering Fabric client receiver packet={}", id.id());
            if (!ClientPlayNetworking.registerGlobalReceiver(id.id(), (game, listener, buf, reply) -> {
                T packet = codec.decode(buf);
                game.execute(() -> HookahPackets.deliver(packet, game.player, handler));
            })) {
                throw new IllegalStateException("Duplicate client handler for " + id.id());
            }
        }
    }

    private static FriendlyByteBuf encode(HookahPayload packet) {
        var writer = WRITERS.get(packet.type());
        if (writer == null) throw new IllegalArgumentException("Unregistered packet " + packet.type().id());
        var buf = PacketByteBufs.create();
        try {
            writer.accept(buf, packet);
            HookahMod.LOGGER.debug("Encoded fabric packet={} bytes={}", packet.type().id(), buf.readableBytes());
            return buf;
        } catch (RuntimeException | Error failure) {
            HookahMod.LOGGER.error("Fabric packet encoding failed packet={}", packet.type().id(), failure);
            buf.release();
            throw failure;
        }
    }

    public static void sendToPlayer(ServerPlayer player, HookahPayload packet) {
        HookahMod.LOGGER.debug("Sending packet={} player={}", packet.type().id(), player.getUUID());
        ServerPlayNetworking.send(player, packet.type().id(), encode(packet));
    }

    public static void sendToServer(HookahPayload packet) {
        HookahMod.LOGGER.debug("Sending packet={} to server", packet.type().id());
        ClientPlayNetworking.send(packet.type().id(), encode(packet));
    }
}
