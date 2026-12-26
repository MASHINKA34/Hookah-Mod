package com.hookahmod.network;

import com.hookahmod.HookahMod;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.function.BiConsumer;

public final class NetworkHandler {
    private NetworkHandler() {}

    public static void register() {
        HookahPackets.toServer(new Binding(true));
        HookahPackets.toClient(new Binding(false));
        HookahMod.LOGGER.info("Registered Fabric payloads and server receivers");
    }

    private record Binding(boolean server) implements HookahPackets.Registrar {
        @Override public <T extends CustomPacketPayload> void add(Class<T> payload, CustomPacketPayload.Type<T> id,
                StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, Player> handler) {
            HookahMod.LOGGER.debug("Registering Fabric packet={} toServer={}", id.id(), server);
            if (server) {
                PayloadTypeRegistry.playC2S().register(id, codec);
                if (!ServerPlayNetworking.registerGlobalReceiver(id,
                        (p, ctx) -> HookahPackets.deliver(p, ctx.player(), handler))) {
                    throw new IllegalStateException("Duplicate server handler for " + id.id());
                }
            } else {
                PayloadTypeRegistry.playS2C().register(id, codec);
            }
        }
    }

    public static final class Client implements HookahPackets.Registrar {
        @Override public <T extends CustomPacketPayload> void add(Class<T> payload, CustomPacketPayload.Type<T> id,
                StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, Player> handler) {
            HookahMod.LOGGER.debug("Registering Fabric client receiver packet={}", id.id());
            if (!ClientPlayNetworking.registerGlobalReceiver(id,
                    (p, ctx) -> HookahPackets.deliver(p, ctx.player(), handler))) {
                throw new IllegalStateException("Duplicate client handler for " + id.id());
            }
        }
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload packet) {
        HookahMod.LOGGER.debug("Sending packet={} player={}", packet.type().id(), player.getUUID());
        ServerPlayNetworking.send(player, packet);
    }

    public static void sendToServer(CustomPacketPayload packet) {
        HookahMod.LOGGER.debug("Sending packet={} to server", packet.type().id());
        ClientPlayNetworking.send(packet);
    }
}
