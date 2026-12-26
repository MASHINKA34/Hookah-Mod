package com.hookahmod.network;

import com.hookahmod.HookahMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

import java.util.function.BiConsumer;

public final class NetworkHandler {
    private static final SimpleChannel CHANNEL = ChannelBuilder.named(HookahMod.id("play"))
            .networkProtocolVersion(1).simpleChannel();

    private NetworkHandler() {}

    public static void register() {
        HookahPackets.toServer(new Binding(true));
        HookahPackets.toClient(new Binding(false));
        CHANNEL.build();
        HookahMod.LOGGER.info("Registered Forge hookah packets protocol=1");
    }

    private record Binding(boolean server) implements HookahPackets.Registrar {
        @Override public <T extends CustomPacketPayload> void add(Class<T> payload, CustomPacketPayload.Type<T> id,
                StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, Player> handler) {
            HookahMod.LOGGER.debug("Binding Forge packet id={} toServer={}", id.id(), server);
            var direction = server ? NetworkDirection.PLAY_TO_SERVER : NetworkDirection.PLAY_TO_CLIENT;
            CHANNEL.messageBuilder(payload, direction).codec(codec)
                    .consumerMainThread((p, ctx) -> HookahPackets.deliver(p,
                            server ? ctx.getSender() : ClientReceiver.localPlayer(), handler))
                    .add();
        }
    }

    // Only the clientbound handler may resolve the Minecraft client class.
    private static final class ClientReceiver {
        static Player localPlayer() {
            return net.minecraft.client.Minecraft.getInstance().player;
        }
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload packet) {
        HookahMod.LOGGER.debug("Sending packet={} player={}", packet.type().id(), player.getUUID());
        CHANNEL.send(packet, PacketDistributor.PLAYER.with(player));
    }

    public static void sendToServer(CustomPacketPayload packet) {
        HookahMod.LOGGER.debug("Sending packet={} to server", packet.type().id());
        CHANNEL.send(packet, PacketDistributor.SERVER.noArg());
    }
}
