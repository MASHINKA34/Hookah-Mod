package com.hookahmod.network;

import com.hookahmod.HookahMod;
import com.hookahmod.config.HookahConfig;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/** 1.12 instantiates IMessage using a no-arg constructor. Keep the two wire directions separate. */
public final class NetworkHandler {
    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(HookahMod.MOD_ID);
    private static final Binding SERVER = new Binding(Side.SERVER);
    private static final Binding CLIENT = new Binding(Side.CLIENT);

    private NetworkHandler() {}

    public static void register() {
        HookahPackets.toServer(SERVER);
        HookahPackets.toClient(CLIENT);
        CLIENT.add(Settings.class, Settings.TYPE, Settings.CODEC, (packet, player) -> HookahConfig.SPEC.apply(packet.values));
        CLIENT.add(com.hookahmod.registry.SmokeColor.Burst.class, com.hookahmod.registry.SmokeColor.Burst.TYPE,
                com.hookahmod.registry.SmokeColor.Burst.CODEC, com.hookahmod.registry.SmokeColor.Burst::receive);
        CHANNEL.registerMessage(NetworkHandler::receive, ToServer.class, 0, Side.SERVER);
        CHANNEL.registerMessage(NetworkHandler::receive, ToClient.class, 1, Side.CLIENT);
        HookahMod.LOGGER.info("Registered 1.12 Forge packets server={} client={}", SERVER.types.size(), CLIENT.types.size());
    }

    private static IMessage receive(Envelope message, MessageContext context) {
        if (context.side != message.binding.side) {
            HookahMod.LOGGER.warn("Discarded packet={} side={} expected={}", message.index, context.side, message.binding.side);
            return null;
        }
        var game = FMLCommonHandler.instance().getWorldThread(context.netHandler);
        game.addScheduledTask(() -> {
            EntityPlayer player = context.side == Side.SERVER ? context.getServerHandler().player : ClientReceiver.localPlayer();
            message.binding.types.get(message.index).deliver(message.payload, player);
        });
        return null;
    }

    private record Entry<T extends HookahPayload>(Class<T> type, PacketCodec<T> codec, BiConsumer<T, EntityPlayer> handler) {
        void write(PacketBuffer buf, HookahPayload packet) { codec.encode(buf, type.cast(packet)); }
        void deliver(HookahPayload packet, EntityPlayer player) { HookahPackets.deliver(type.cast(packet), player, handler); }
    }

    private static final class Binding implements HookahPackets.Registrar {
        final Side side;
        final List<Entry<?>> types = new ArrayList<>();
        Binding(Side side) { this.side = side; }

        @Override public <T extends HookahPayload> void add(Class<T> payload, HookahPayload.Type<T> id,
                PacketCodec<T> codec, BiConsumer<T, EntityPlayer> handler) {
            HookahMod.LOGGER.debug("Registered packet={} side={} index={}", id.id(), side, types.size());
            types.add(new Entry<>(payload, codec, handler));
        }
    }

    public abstract static class Envelope implements IMessage {
        private final Binding binding;
        private int index;
        private HookahPayload payload;

        Envelope(Binding binding) { this.binding = binding; }
        Envelope(Binding binding, HookahPayload payload) {
            this(binding);
            this.payload = payload;
            for (int i = 0; i < binding.types.size(); i++) {
                if (binding.types.get(i).type.isInstance(payload)) {
                    index = i;
                    return;
                }
            }
            throw new IllegalArgumentException("Unregistered packet " + payload.type().id() + " for " + binding.side);
        }

        @Override public void fromBytes(ByteBuf data) {
            PacketBuffer buf = new PacketBuffer(data);
            int bytes = buf.readableBytes();
            try {
                index = buf.readVarInt();
                if (index < 0 || index >= binding.types.size()) throw new IllegalArgumentException("Invalid packet index " + index);
                payload = binding.types.get(index).codec.decode(buf);
                if (buf.isReadable()) throw new IllegalArgumentException("Trailing data " + buf.readableBytes());
                HookahMod.LOGGER.debug("Decoded packet={} direction={} bytes={}", payload.type().id(), binding.side, bytes);
            } catch (RuntimeException error) {
                HookahMod.LOGGER.error("Packet decode failed direction={} bytes={} index={}", binding.side, bytes, index, error);
                throw error;
            }
        }

        @Override public void toBytes(ByteBuf data) {
            var buf = new PacketBuffer(data);
            buf.writeVarInt(index);
            binding.types.get(index).write(buf, payload);
            HookahMod.LOGGER.debug("Encoded packet={} direction={} bytes={}", payload.type().id(), binding.side, data.readableBytes());
        }
    }

    public static final class ToServer extends Envelope {
        public ToServer() { super(SERVER); }
        ToServer(HookahPayload packet) { super(SERVER, packet); }
    }

    public static final class ToClient extends Envelope {
        public ToClient() { super(CLIENT); }
        ToClient(HookahPayload packet) { super(CLIENT, packet); }
    }

    private record Settings(double[] values) implements HookahPayload {
        static final Type<Settings> TYPE = new Type<>(HookahMod.id("server_config"));
        static final PacketCodec<Settings> CODEC = new PacketCodec<>(buf -> {
            double[] values = HookahConfig.SPEC.snapshot();
            if (buf.readVarInt() != values.length) throw new IllegalArgumentException("Unexpected settings count");
            for (int i = 0; i < values.length; i++) values[i] = buf.readDouble();
            return new Settings(values);
        }, (buf, packet) -> {
            buf.writeVarInt(packet.values.length);
            for (double value : packet.values) buf.writeDouble(value);
        });
        @Override public Type<Settings> type() { return TYPE; }
    }

    @net.minecraftforge.fml.relauncher.SideOnly(Side.CLIENT)
    private static final class ClientReceiver {
        static EntityPlayer localPlayer() { return net.minecraft.client.Minecraft.getMinecraft().player; }
    }

    public static void sendSettings(EntityPlayerMP player) {
        sendToPlayer(player, new Settings(HookahConfig.SPEC.snapshot()));
    }

    public static void sendToPlayer(EntityPlayerMP player, HookahPayload packet) {
        HookahMod.LOGGER.debug("Sending packet={} player={}", packet.type().id(), player.getUniqueID());
        CHANNEL.sendTo(new ToClient(packet), player);
    }

    public static void sendToServer(HookahPayload packet) {
        HookahMod.LOGGER.debug("Sending packet={} to server", packet.type().id());
        CHANNEL.sendToServer(new ToServer(packet));
    }
}
