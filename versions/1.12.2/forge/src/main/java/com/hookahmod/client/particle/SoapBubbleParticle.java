package com.hookahmod.client.particle;

import com.hookahmod.HookahMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public final class SoapBubbleParticle extends Particle {
    public static final ResourceLocation SPRITE = HookahMod.id("particle/soap_bubble");

    public SoapBubbleParticle(World level, double x, double y, double z, double vx, double vy, double vz) {
        super(level, x, y, z);
        motionX = vx;
        motionY = vy;
        motionZ = vz;
        particleGravity = -.015F;
        canCollide = false;
        particleMaxAge = 80 + rand.nextInt(61);
        particleScale = .7F + rand.nextFloat() * .8F;
        particleAlpha = .78F;
        setParticleTexture(Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(SPRITE.toString()));
    }

    @Override public int getFXLayer() { return 1; }

    @Override public void onUpdate() {
        super.onUpdate();
        if (isExpired) return;
        double correction = .985 / .98;
        motionX = motionX * correction + Math.sin(particleAge * .22 + particleMaxAge) * .0009;
        motionY *= correction;
        motionZ = motionZ * correction + Math.cos(particleAge * .18 + particleMaxAge) * .0009;
        particleAlpha = .78F * Math.min(1F, (particleMaxAge - particleAge) / 20F);
    }
}
