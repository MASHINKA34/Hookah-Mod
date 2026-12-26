package com.hookahmod.client;

import com.hookahmod.HookahMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.shader.Shader;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import java.util.List;

public record LegacyView(Vec3d getPosition, float getYRot, float getXRot) {
    public static LegacyView current() {
        var render = Minecraft.getMinecraft().getRenderManager();
        return new LegacyView(new Vec3d(render.viewerPosX, render.viewerPosY, render.viewerPosZ),
                render.playerViewY, render.playerViewX);
    }

    private static final java.nio.FloatBuffer MATRIX = org.lwjgl.BufferUtils.createFloatBuffer(16);

    public static void matrix(int name, java.nio.FloatBuffer out) {
        org.lwjgl.opengl.GL11.glGetFloat(name, out);
    }

    public static void matrix(int name, float[] out) {
        MATRIX.clear();
        org.lwjgl.opengl.GL11.glGetFloat(name, MATRIX);
        MATRIX.get(out);
    }

    public static float lerp(float t, float from, float to) { return from + t * (to - from); }

    public static List<Shader> passes(ShaderGroup group) {
        try {
            return ObfuscationReflectionHelper.getPrivateValue(ShaderGroup.class, group, "field_148031_d");
        } catch (RuntimeException error) {
            HookahMod.LOGGER.error("Cannot get shader passes group={}", group.getShaderGroupName(), error);
            throw error;
        }
    }
}
