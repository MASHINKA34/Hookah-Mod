package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import com.hookahmod.config.HookahConfig;
import com.hookahmod.network.HookahPayload;
import com.hookahmod.network.NetworkHandler;
import com.hookahmod.network.PacketCodec;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/** Legacy vanilla particle packets have no field for an RGB color. */
public record SmokeColor(float red, float green, float blue, boolean bubble) {
    public static final SmokeColor PLAIN = new SmokeColor(.82F, .82F, .82F, false);
    public static final SmokeColor BUBBLE = new SmokeColor(1, 1, 1, true);

    public static SmokeColor create(float r, float g, float b) { return new SmokeColor(r, g, b, false); }

    public void send(WorldServer level, double x, double y, double z, int count,
                     double dx, double dy, double dz, double speed, @Nullable EntityPlayerMP except) {
        var packet = new Burst(this, x, y, z, count, (float) dx, (float) dy, (float) dz, (float) speed);
        double range = bubble ? 32 : HookahConfig.smokeParticleRange;
        for (var candidate : level.playerEntities) {
            if (candidate instanceof EntityPlayerMP player && player != except && player.getDistanceSq(x, y, z) <= range * range) {
                NetworkHandler.sendToPlayer(player, packet);
            }
        }
    }

    @SideOnly(Side.CLIENT)
    public void emit(World level, double x, double y, double z, double dx, double dy, double dz) {
        var manager = net.minecraft.client.Minecraft.getMinecraft().effectRenderer;
        manager.addEffect(bubble
                ? new com.hookahmod.client.particle.SoapBubbleParticle(level, x, y, z, dx, dy, dz)
                : new com.hookahmod.client.particle.ColoredHookahSmokeParticle(level, x, y, z, dx, dy, dz, this));
    }

    public record Burst(SmokeColor color, double x, double y, double z, int count,
                        float dx, float dy, float dz, float speed) implements HookahPayload {
        public static final Type<Burst> TYPE = new Type<>(HookahMod.id("particle_burst"));
        public static final PacketCodec<Burst> CODEC = new PacketCodec<>(buf ->
                new Burst(new SmokeColor(buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readBoolean()),
                        buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readVarInt(),
                        buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat()), (buf, packet) -> {
            var c = packet.color;
            buf.writeFloat(c.red).writeFloat(c.green).writeFloat(c.blue).writeBoolean(c.bubble);
            buf.writeDouble(packet.x).writeDouble(packet.y).writeDouble(packet.z);
            buf.writeVarInt(packet.count);
            buf.writeFloat(packet.dx).writeFloat(packet.dy).writeFloat(packet.dz).writeFloat(packet.speed);
        });

        @Override public Type<Burst> type() { return TYPE; }

        public void receive(net.minecraft.entity.player.EntityPlayer player) {
            if (player == null || !player.world.isRemote || count < 0 || count > 256) {
                HookahMod.LOGGER.warn("Discarded invalid particle burst count={} color={}", count, color);
                return;
            }
            HookahMod.LOGGER.debug("Drawing particle burst count={} color={} pos={},{},{}", count, color, x, y, z);
            if (count == 0) {
                color.emit(player.world, x, y, z, dx * speed, dy * speed, dz * speed);
                return;
            }
            var random = player.world.rand;
            for (int i = 0; i < count; i++) {
                color.emit(player.world, x + random.nextGaussian() * dx, y + random.nextGaussian() * dy,
                        z + random.nextGaussian() * dz, random.nextGaussian() * speed, random.nextGaussian() * speed,
                        random.nextGaussian() * speed);
            }
        }
    }
}
