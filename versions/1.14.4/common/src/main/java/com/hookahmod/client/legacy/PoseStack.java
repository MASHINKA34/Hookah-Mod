package com.hookahmod.client.legacy;

import com.hookahmod.HookahMod;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;
import java.util.ArrayDeque;

/** Local transforms for the pre-1.15 fixed-function render pipeline. Only used on the render thread. */
public final class PoseStack {
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);
    private final ArrayDeque<Pose> stack = new ArrayDeque<>();

    public record Pose(Matrix4f pose, Matrix3f normal) {}

    public PoseStack() {
        stack.push(new Pose(new Matrix4f(), new Matrix3f()));
    }

    public Pose last() { return stack.element(); }

    public void pushPose() {
        Pose parent = last();
        stack.push(new Pose(new Matrix4f(parent.pose), new Matrix3f(parent.normal)));
    }

    public void popPose() { stack.pop(); }

    public void translate(double x, double y, double z) {
        last().pose.translate((float) x, (float) y, (float) z);
    }

    public void scale(float x, float y, float z) {
        last().pose.scale(x, y, z);
        last().normal.scale(1 / x, 1 / y, 1 / z);
    }

    public void mulPose(Quaternionf rotation) {
        last().pose.rotate(rotation);
        last().normal.rotate(rotation);
    }

    public void applyBody(ModelPart body) {
        translate(body.x / 16F, body.y / 16F, body.z / 16F);
        mulPose(new Quaternionf().rotationZYX(body.zRot, body.yRot, body.xRot));
    }

    public void apply() {
        MATRIX.clear();
        GlStateManager.multMatrix(last().pose.get(MATRIX));
    }

    public static Matrix4f projection() {
        MATRIX.clear();
        GL11.glGetFloatv(GL11.GL_PROJECTION_MATRIX, MATRIX);
        return new Matrix4f(MATRIX);
    }

    public static Quaternionf xDegrees(float angle) { return new Quaternionf().rotationX((float) Math.toRadians(angle)); }
    public static Quaternionf yDegrees(float angle) { return new Quaternionf().rotationY((float) Math.toRadians(angle)); }
    public static Quaternionf zDegrees(float angle) { return new Quaternionf().rotationZ((float) Math.toRadians(angle)); }
    public static int pack(int block, int sky) { return (block << 4) | (sky << 20); }

    public static void renderBlock(BlockState state, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
        buffers.endBatch();
        GlStateManager.pushMatrix();
        try {
            stack.apply();
            var renderer = Minecraft.getInstance().getBlockRenderer();
            renderer.renderSingleBlock(state, 1.0F);
        } catch (RuntimeException error) {
            HookahMod.LOGGER.error("Worn hookah render failed state={} light={} overlay={}", state, light, overlay, error);
            throw error;
        } finally {
            GlStateManager.popMatrix();
        }
    }
}
