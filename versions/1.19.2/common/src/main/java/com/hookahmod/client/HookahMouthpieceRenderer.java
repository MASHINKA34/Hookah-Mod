package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.item.HookahMouthpieceItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;

public final class HookahMouthpieceRenderer extends GeoItemRenderer<HookahMouthpieceItem> {
    private static final float FIRST_PERSON_TILT = -18.0F;
    private static final float FIRST_PERSON_YAW = 38.0F;
    private TransformType perspective;

    public HookahMouthpieceRenderer() {
        super(new AnimatedGeoModel<HookahMouthpieceItem>() {
            @Override public ResourceLocation getModelResource(HookahMouthpieceItem item) {
                return HookahMod.id("geo/item/hookah_mouthpiece.geo.json");
            }
            @Override public ResourceLocation getTextureResource(HookahMouthpieceItem item) {
                return HookahMod.id("textures/item/hookah_mouthpiece.png");
            }
            @Override public ResourceLocation getAnimationResource(HookahMouthpieceItem item) {
                return HookahMod.id("animations/item/hookah_mouthpiece.animation.json");
            }
        });
        HookahMod.LOGGER.debug("Created GeckoLib 3 mouthpiece renderer");
    }

    @Override
    public void renderByItem(ItemStack stack, TransformType view, PoseStack pose, MultiBufferSource buffers,
                             int light, int overlay) {
        TransformType previous = perspective;
        perspective = view;
        pose.pushPose();
        try {
            transform(pose, stack, view, Minecraft.getInstance().getFrameTime());
            super.renderByItem(stack, view, pose, buffers, light, overlay);
        } finally {
            pose.popPose();
            perspective = previous;
        }
    }

    @Override
    public void renderCubesOfBone(GeoBone bone, PoseStack pose, VertexConsumer buffer, int light, int overlay,
                                  float red, float green, float blue, float alpha) {
        if ("bone".equals(bone.getName())) MouthpieceAttachment.capture(pose, currentItemStack, perspective);
        super.renderCubesOfBone(bone, pose, buffer, light, overlay, red, green, blue, alpha);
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
            default -> { /* Use the default GeckoLib transform. */ }
        }
    }

    private static void translate(PoseStack ps, float x, float y, float z) {
        ps.translate(x / 16f, y / 16f, z / 16f);
    }

    private static void rotateXYZ(PoseStack ps, float x, float y, float z) {
        if (x != 0f) ps.mulPose(com.mojang.math.Vector3f.XP.rotationDegrees(x));
        if (y != 0f) ps.mulPose(com.mojang.math.Vector3f.YP.rotationDegrees(y));
        if (z != 0f) ps.mulPose(com.mojang.math.Vector3f.ZP.rotationDegrees(z));
    }
}
