package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.item.HookahMouthpieceItem;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.model.ItemCameraTransforms.TransformType;
import net.minecraft.item.ItemStack;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;
import software.bernie.geckolib3.util.RenderUtils;

public abstract class LegacyMouthpieceRenderer extends GeoItemRenderer<HookahMouthpieceItem> {
    LegacyMouthpieceRenderer(AnimatedGeoModel<HookahMouthpieceItem> model) {
        super(model);
        HookahMod.LOGGER.debug("Using legacy GeckoLib bone transforms for the hose attachment");
    }

    // The 1.15 item renderer omits the camera view from renderByItem.
    private static TransformType currentView = TransformType.NONE;

    public static void setView(TransformType view) {
        currentView = view;
        HookahMod.LOGGER.debug("Drawing legacy mouthpiece view={}", view);
    }

    static TransformType view() { return currentView; }

    static void captureBone(GeoBone bone, MatrixStack pose, ItemStack stack, TransformType view) {
        pose.pushPose();
        try {
            RenderUtils.translate(bone, pose);
            RenderUtils.moveToPivot(bone, pose);
            RenderUtils.rotate(bone, pose);
            RenderUtils.scale(bone, pose);
            RenderUtils.moveBackFromPivot(bone, pose);
            MouthpieceAttachment.capture(pose, stack, view);
        } finally {
            pose.popPose();
        }
    }
}
