package com.hookahmod.client.particle;

import com.hookahmod.registry.SmokeColor;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.World;

/** Use the smoke frames on the 1.12 particle sheet. */
public final class ColoredHookahSmokeParticle extends Particle {
    public ColoredHookahSmokeParticle(World level, double x, double y, double z,
                                      double vx, double vy, double vz, SmokeColor color) {
        super(level, x, y, z);
        motionX = vx;
        motionY = vy;
        motionZ = vz;
        particleScale = 1.6F + rand.nextFloat() * .8F;
        particleMaxAge = 80 + rand.nextInt(51);
        particleGravity = -.003F;
        particleAlpha = .9F;
        setParticleTextureIndex(7);
        setRBGColorF(tint(color.red()), tint(color.green()), tint(color.blue()));
    }

    private static float tint(float value) { return .18F + value * .82F; }

    @Override public void onUpdate() {
        super.onUpdate();
        if (isExpired) return;
        setParticleTextureIndex(Math.max(0, 7 - particleAge * 8 / particleMaxAge));
        particleScale += .009F;
        particleAlpha = .9F * Math.min(1F, (particleMaxAge - particleAge) / 40F);
    }
}
