package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;

import java.util.function.Supplier;

public final class ModParticles {
    public static final ContentRegistry<ParticleType<?>> PARTICLES = new ContentRegistry<>(Registries.PARTICLE_TYPE);
    public static final Supplier<ParticleType<SmokeColor>> COLORED_HOOKAH_SMOKE =
            PARTICLES.register("colored_hookah_smoke", () -> {
                HookahMod.LOGGER.debug("Registered colored smoke particle with RGB payload");
                return new ParticleType<SmokeColor>(true, SmokeColor.READER) {
                    @Override public Codec<SmokeColor> codec() { return SmokeColor.CODEC; }
                };
            });
    public static final Supplier<SimpleParticleType> SOAP_BUBBLE =
            PARTICLES.register("soap_bubble", () -> new SimpleParticleType(false));

    private ModParticles() {}
}
