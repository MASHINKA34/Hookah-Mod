package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.DustParticleOptionsBase;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.ExtraCodecs;
import org.joml.Vector3f;

import java.util.Locale;

public record SmokeColor(Vector3f color) implements ParticleOptions {
    public static final Codec<SmokeColor> CODEC = ExtraCodecs.VECTOR3F.xmap(SmokeColor::new, SmokeColor::color);
    public static final Deserializer<SmokeColor> READER = new Deserializer<>() {
        @Override public SmokeColor fromCommand(ParticleType<SmokeColor> type, StringReader input) throws CommandSyntaxException {
            input.expect(' ');
            return new SmokeColor(DustParticleOptionsBase.readVector3f(input));
        }

        @Override public SmokeColor fromNetwork(ParticleType<SmokeColor> type, FriendlyByteBuf buffer) {
            return new SmokeColor(DustParticleOptionsBase.readVector3f(buffer));
        }
    };

    public static SmokeColor create(ParticleType<SmokeColor> type, float red, float green, float blue) {
        return new SmokeColor(new Vector3f(red, green, blue));
    }

    public float getRed() { return color.x(); }
    public float getGreen() { return color.y(); }
    public float getBlue() { return color.z(); }
    public float getAlpha() { return 1; }

    @Override public ParticleType<?> getType() { return ModParticles.COLORED_HOOKAH_SMOKE.get(); }
    @Override public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(color.x()).writeFloat(color.y()).writeFloat(color.z());
    }

    @Override public String writeToString() {
        return String.format(Locale.ROOT, "%s %.4f %.4f %.4f", HookahMod.id("colored_hookah_smoke"), color.x(), color.y(), color.z());
    }
}
