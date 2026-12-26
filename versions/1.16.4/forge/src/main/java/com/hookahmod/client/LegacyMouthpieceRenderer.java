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

abstract class LegacyMouthpieceRenderer extends GeoItemRenderer<HookahMouthpieceItem> {
    LegacyMouthpieceRenderer(AnimatedGeoModel<HookahMouthpieceItem> model) {
        super(model);
        HookahMod.LOGGER.debug("Using legacy GeckoLib bone transforms for the hose attachment");
    }

    // Early GeckoLib assigns the same key to every named stack. Use the same
    // per-stack key here and when picking the animation for a player's hand.
    @Override public Integer getUniqueID(HookahMouthpieceItem item) {
        return java.util.Objects.hash(currentItemStack);
    }

    // renderRecursively runs before the bone transform on GeckoLib 3.0.9.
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
