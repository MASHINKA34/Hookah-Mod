package com.hookahmod.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

final class LegacyTransforms {
    private static final float[] VIEW = new float[16];

    private LegacyTransforms() {}

    static Matrix4f matrix(Matrix4f source) { return new Matrix4f(source); }

    static Quaternionf cameraRotation(Camera camera) {
        return new Quaternionf().rotationYXZ((float) Math.toRadians(180 - camera.getYRot()),
                (float) Math.toRadians(-camera.getXRot()), 0);
    }

    // LivingRenderer has already applied the player's body and arm transforms to the OpenGL stack.
    static Matrix4f world(Matrix4f local) {
        GL11.glGetFloatv(GL11.GL_MODELVIEW_MATRIX, VIEW);
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        return new Matrix4f().rotation(cameraRotation(camera)).mul(new Matrix4f().set(VIEW)).mul(local);
    }

    static Vector3f vector(Vec3 point) {
        return new Vector3f((float) point.x, (float) point.y, (float) point.z);
    }

    static Vec3 point(Vector3f vector) { return new Vec3(vector.x, vector.y, vector.z); }
    static Quaternionf rotation(Quaternionf rotation) { return rotation; }
}
