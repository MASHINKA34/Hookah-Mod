package com.hookahmod.network;

import com.hookahmod.HookahMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.function.BiConsumer;

public final class NetworkHandler {
    private NetworkHandler() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(HookahMod.MOD_ID).versioned("1.0");
        HookahPackets.toServer(new Binding(registrar, true));
        HookahPackets.toClient(new Binding(registrar, false));
        HookahMod.LOGGER.info("Registered NeoForge hookah packets protocol=1.0");
    }

    private record Binding(PayloadRegistrar registrar, boolean server) implements HookahPackets.Registrar {
        @Override public <T extends CustomPacketPayload> void add(Class<T> payload, CustomPacketPayload.Type<T> id,
                StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, Player> handler) {
            HookahMod.LOGGER.debug("Binding NeoForge packet id={} toServer={}", id.id(), server);
            if (server) registrar.playToServer(id, codec, (p, ctx) -> receive(p, ctx, handler));
            else registrar.playToClient(id, codec, (p, ctx) -> receive(p, ctx, handler));
        }
    }

    public static <T extends CustomPacketPayload> void receive(T packet, IPayloadContext ctx, BiConsumer<T, Player> handler) {
        ctx.enqueueWork(() -> HookahPackets.deliver(packet, ctx.player(), handler));
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload packet) {
        HookahMod.LOGGER.debug("Sending packet={} player={}", packet.type().id(), player.getUUID());
        PacketDistributor.sendToPlayer(player, packet);
    }

    public static void sendToServer(CustomPacketPayload packet) {
        HookahMod.LOGGER.debug("Sending packet={} to server", packet.type().id());
        PacketDistributor.sendToServer(packet);
    }
}
