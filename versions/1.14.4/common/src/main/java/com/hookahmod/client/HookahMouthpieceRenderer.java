package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.item.HookahMouthpieceItem;
import com.hookahmod.client.legacy.PoseStack;
import com.hookahmod.client.legacy.VertexConsumer;
import net.minecraft.client.Minecraft;
import com.hookahmod.client.legacy.MultiBufferSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import com.hookahmod.client.legacy.RenderType;

import java.io.IOException;
import java.util.Map;
import java.util.WeakHashMap;

public final class HookahMouthpieceRenderer {
    private static final ResourceLocation TEXTURE = HookahMod.id(MouthpieceGeometry.TEXTURE);
    private static final float FIRST_PERSON_TILT = -18.0F;
    private static final float FIRST_PERSON_YAW = 38.0F;
    private static final Map<ItemStack, Motion> MOTIONS = new WeakHashMap<>();
    private static TransformType perspective = TransformType.NONE;
    private static MouthpieceGeometry geometry;
    private record Motion(boolean drawing, long start) {}

    private HookahMouthpieceRenderer() {}

    public static void setView(TransformType view) { perspective = view; }

    static void animate(ItemStack stack, boolean drawing, long time) {
        if (!(stack.getItem() instanceof HookahMouthpieceItem)) return;
        MOTIONS.put(stack, new Motion(drawing, time));
        HookahMod.LOGGER.debug("Playing native mouthpiece animation={} tick={}", drawing ? "smoking" : "return", time);
    }

    public static void reload() {
        long start = System.nanoTime();
        try (var mesh = LegacyModelResources.open("hookahmod:" + MouthpieceGeometry.GEOMETRY);
             var animation = LegacyModelResources.open("hookahmod:" + MouthpieceGeometry.MOTION)) {
            geometry = new MouthpieceGeometry(mesh, animation);
            HookahMod.LOGGER.info("Loaded mouthpiece geometry and animations vertices={} durationMs={}",
                    geometry.vertices.size(), (System.nanoTime() - start) / 1_000_000);
        } catch (IOException | RuntimeException error) {
            HookahMod.LOGGER.error("Loading mouthpiece model={} animations={} failed",
                    MouthpieceGeometry.GEOMETRY, MouthpieceGeometry.MOTION, error);
            throw new IllegalStateException("Cannot load hookah mouthpiece", error);
        }
    }

    public static void draw(ItemStack stack) {
        var player = Minecraft.getInstance().player;
        int light = perspective == TransformType.GUI || player == null ? 15728880 : player.getLightColor();
        try (var buffers = new MultiBufferSource()) {
            render(stack, new PoseStack(), buffers, light, 0);
        }
    }

    private static void render(ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var game = Minecraft.getInstance();
        if (geometry == null) reload();
        float delta = game.getFrameTime();
        pose.pushPose();
        try {
            transform(pose, stack, perspective, delta);
            pose.translate(.5, .5, .5);
            Motion motion = MOTIONS.get(stack);
            if (motion != null && game.level != null) {
                float elapsed = game.level.getGameTime() - motion.start + delta;
                float angle = geometry.angle(motion.drawing, elapsed);
                if (angle != 0) rotateXYZ(pose, 0, 0, angle);
            }
            MouthpieceAttachment.capture(pose, stack, perspective);
            VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
            var transform = pose.last();
            for (var v : geometry.vertices) {
                buffer.vertex(transform.pose(), v.x(), v.y(), v.z()).color(255, 255, 255, 255)
                        .uv(v.u(), v.v()).overlayCoords(overlay).uv2(light)
                        .normal(transform.normal(), v.nx(), v.ny(), v.nz()).endVertex();
            }
        } finally {
            pose.popPose();
        }
    }

    private static void transform(PoseStack poseStack, ItemStack stack, TransformType ctx, float partialTick) {
        switch (ctx) {
            case GUI -> {
                translate(poseStack, 0.25f, 0.25f, 0f);
                rotateXYZ(poseStack, 35f, 74f, 0f);
                poseStack.scale(0.99f, 1.0f, 1.0f);
            }
            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> MouthpieceDrawPose.applyWrist(poseStack,
                    stack, ctx == TransformType.THIRD_PERSON_RIGHT_HAND ? HumanoidArm.RIGHT : HumanoidArm.LEFT);
            case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
                boolean right = ctx == TransformType.FIRST_PERSON_RIGHT_HAND;
                var viewer = Minecraft.getInstance().player;
                float draw = viewer == null ? 0 : MouthpieceDrawPose.firstPersonAmount(viewer,
                        right ? HumanoidArm.RIGHT : HumanoidArm.LEFT, partialTick);
                int side = right ? 1 : -1;
                float arc = 4 * draw * (1 - draw);
                translate(poseStack, -side * 4.9f * draw, 0.25f + 3.5f * draw + 0.35f * arc, -0.75f + 2.4f * draw);
                rotateXYZ(poseStack, FIRST_PERSON_TILT - 11 * draw, -side * (FIRST_PERSON_YAW - 6 * draw), side * 4 * arc);
            }
            case HEAD -> {
                translate(poseStack, 0f, 7.25f, 0f);
                rotateXYZ(poseStack, 19f, 0f, 0f);
            }
            case FIXED ->
                rotateXYZ(poseStack, 43f, 95f, 4f);
            default -> { /* Keep the item centered. */ }
        }
    }

    private static void translate(PoseStack ps, float x, float y, float z) {
        ps.translate(x / 16f, y / 16f, z / 16f);
    }

    private static void rotateXYZ(PoseStack ps, float x, float y, float z) {
        if (x != 0f) ps.mulPose(PoseStack.xDegrees(x));
        if (y != 0f) ps.mulPose(PoseStack.yDegrees(y));
        if (z != 0f) ps.mulPose(PoseStack.zDegrees(z));
    }
}
