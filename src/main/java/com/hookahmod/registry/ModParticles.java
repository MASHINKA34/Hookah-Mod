package com.hookahmod.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.function.Supplier;

public final class ModParticles {

    public static final ContentRegistry<ParticleType<?>> PARTICLES =
            new ContentRegistry<>(Registries.PARTICLE_TYPE);

    public static final Supplier<ParticleType<ColorParticleOption>> COLORED_HOOKAH_SMOKE =
            PARTICLES.register("colored_hookah_smoke", () -> new ParticleType<ColorParticleOption>(true) {
                @Override
                public MapCodec<ColorParticleOption> codec() {
                    return ColorParticleOption.codec(this);
                }

                @Override
                public StreamCodec<? super RegistryFriendlyByteBuf, ColorParticleOption> streamCodec() {
                    return ColorParticleOption.streamCodec(this);
                }
            });

    public static final Supplier<SimpleParticleType> SOAP_BUBBLE =
            PARTICLES.register("soap_bubble", () -> new SimpleParticleType(false));

    private ModParticles() {}
}
