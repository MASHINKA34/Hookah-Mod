package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.util.RenderUtils;

final class LegacySocket {
    private LegacySocket() {}

    // GeckoLib 3.0.11 only exposes the pose before it applies the current bone.
    static void capture(GeoBone bone, PoseStack pose, ItemStack stack, TransformType view) {
        pose.pushPose();
        try {
            RenderUtils.translate(bone, pose);
            RenderUtils.moveToPivot(bone, pose);
            RenderUtils.rotate(bone, pose);
            RenderUtils.scale(bone, pose);
            RenderUtils.moveBackFromPivot(bone, pose);
            MouthpieceAttachment.capture(pose, stack, view);
            HookahMod.LOGGER.debug("Captured animated hose socket bone={} view={}", bone.getName(), view);
        } finally {
            pose.popPose();
        }
    }
}
