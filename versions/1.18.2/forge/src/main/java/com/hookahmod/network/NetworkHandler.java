package com.hookahmod.network;

import com.hookahmod.HookahMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkRegistry.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.BiConsumer;

public final class NetworkHandler {
    private static final String VERSION = "1";
    private static int discriminator;
    private static final SimpleChannel CHANNEL = ChannelBuilder.named(HookahMod.id("play"))
            .networkProtocolVersion(() -> VERSION)
            .clientAcceptedVersions(VERSION::equals).serverAcceptedVersions(VERSION::equals).simpleChannel();

    private NetworkHandler() {}

    public static void register() {
        HookahPackets.toServer(new Binding(true));
        HookahPackets.toClient(new Binding(false));
        HookahMod.LOGGER.info("Registered Forge hookah packets protocol=1");
    }

    private record Binding(boolean server) implements HookahPackets.Registrar {
        @Override public <T extends HookahPayload> void add(Class<T> payload, HookahPayload.Type<T> id,
                PacketCodec<T> codec, BiConsumer<T, Player> handler) {
            HookahMod.LOGGER.debug("Binding Forge packet id={} toServer={}", id.id(), server);
            var direction = server ? NetworkDirection.PLAY_TO_SERVER : NetworkDirection.PLAY_TO_CLIENT;
            CHANNEL.messageBuilder(payload, discriminator++, direction)
                    .encoder((packet, buf) -> codec.encode(buf, packet))
                    .decoder(codec::decode)
                    .consumer((packet, supplier) -> {
                        var context = supplier.get();
                        context.enqueueWork(() -> HookahPackets.deliver(packet,
                                server ? context.getSender() : ClientReceiver.localPlayer(), handler));
                        context.setPacketHandled(true);
                    })
                    .add();
        }
    }

    // Only the clientbound handler may resolve the Minecraft client class.
    private static final class ClientReceiver {
        static Player localPlayer() {
            return net.minecraft.client.Minecraft.getInstance().player;
        }
    }

    public static void sendToPlayer(ServerPlayer player, HookahPayload packet) {
        HookahMod.LOGGER.debug("Sending packet={} player={}", packet.type().id(), player.getUUID());
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendToServer(HookahPayload packet) {
        HookahMod.LOGGER.debug("Sending packet={} to server", packet.type().id());
        CHANNEL.sendToServer(packet);
    }
}
