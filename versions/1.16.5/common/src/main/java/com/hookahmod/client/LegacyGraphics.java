package com.hookahmod.client;

import com.hookahmod.HookahMod;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

public final class LegacyGraphics {
    private static final float[] MATRIX = new float[16];

    private LegacyGraphics() {}

    // Before RenderSystem exposed the current matrices, the world and hand
    // projections lived on the OpenGL matrix stacks of the render thread.
    static void projectHand(Vector3f point) {
        GL11.glGetFloatv(GL11.GL_MODELVIEW_MATRIX, MATRIX);
        new Matrix4f().set(MATRIX).transformPosition(point);
        GL11.glGetFloatv(GL11.GL_PROJECTION_MATRIX, MATRIX);
        new Matrix4f().set(MATRIX).transformProject(point);
        HookahMod.LOGGER.debug("Projected mouthpiece point={}", point);
    }

    static void rotateArm(ModelPart arm, Vector3f angles, boolean crouching, float amount, float age, float sign) {
        float bob = -sign * amount;
        arm.xRot = angles.x - (crouching ? 0.4f * amount : 0) + bob * (float) Math.sin(age * 0.067f) * 0.05f;
        arm.yRot = angles.y;
        arm.zRot = angles.z + bob * ((float) Math.cos(age * 0.09f) + 1) * 0.05f;
    }

    public static Vec3 lerp(Vec3 start, Vec3 end, double factor) {
        return start.add(end.subtract(start).scale(factor));
    }
}
