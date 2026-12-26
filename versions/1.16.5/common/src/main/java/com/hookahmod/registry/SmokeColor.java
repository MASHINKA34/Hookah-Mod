package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Locale;

public record SmokeColor(float red, float green, float blue) implements ParticleOptions {
    public static final Codec<SmokeColor> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("red").forGetter(SmokeColor::red),
            Codec.FLOAT.fieldOf("green").forGetter(SmokeColor::green),
            Codec.FLOAT.fieldOf("blue").forGetter(SmokeColor::blue)
    ).apply(instance, SmokeColor::new));

    public static final Deserializer<SmokeColor> READER = new Deserializer<>() {
        @Override public SmokeColor fromCommand(ParticleType<SmokeColor> type, StringReader input)
                throws CommandSyntaxException {
            HookahMod.LOGGER.debug("Parsing smoke color at cursor={}", input.getCursor());
            input.expect(' ');
            float red = input.readFloat();
            input.expect(' ');
            float green = input.readFloat();
            input.expect(' ');
            return create(type, red, green, input.readFloat());
        }

        @Override public SmokeColor fromNetwork(ParticleType<SmokeColor> type, FriendlyByteBuf buffer) {
            return create(type, buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
        }
    };

    public static SmokeColor create(ParticleType<SmokeColor> type, float red, float green, float blue) {
        HookahMod.LOGGER.debug("Decoded hookah smoke color red={} green={} blue={}", red, green, blue);
        return new SmokeColor(red, green, blue);
    }

    public float getRed() { return red; }
    public float getGreen() { return green; }
    public float getBlue() { return blue; }
    public float getAlpha() { return 1; }

    @Override public ParticleType<?> getType() { return ModParticles.COLORED_HOOKAH_SMOKE.get(); }

    @Override public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(red).writeFloat(green).writeFloat(blue);
    }

    @Override public String writeToString() {
        return String.format(Locale.ROOT, "%s %.4f %.4f %.4f", HookahMod.id("colored_hookah_smoke"), red, green, blue);
    }
}
