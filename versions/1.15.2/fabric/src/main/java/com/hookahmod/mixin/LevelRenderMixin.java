package com.hookahmod.mixin;

import com.hookahmod.client.HookahOutline;
import com.hookahmod.client.MouthpieceAttachment;
import com.hookahmod.client.trip.HashishTripManager;
import com.hookahmod.client.trip.TripManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
abstract class LevelRenderMixin {
    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void hookahmod$begin(PoseStack pose, float delta, long time, boolean outline, Camera camera,
                                 GameRenderer game, LightTexture light, Matrix4f projection, CallbackInfo ci) {
        HashishTripManager.updateFrame(delta);
    }

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void hookahmod$end(PoseStack pose, float delta, long time, boolean outline, Camera camera,
                               GameRenderer game, LightTexture light, Matrix4f projection, CallbackInfo ci) {
        TripManager.render(pose, camera);
        MouthpieceAttachment.afterWorld(projection);
    }

    @Inject(method = "renderHitOutline", at = @At("HEAD"), cancellable = true)
    private void hookahmod$outline(PoseStack stack, VertexConsumer lines, Entity viewer, double x, double y, double z,
                                   BlockPos pos, BlockState state, CallbackInfo ci) {
        if (!HookahOutline.render(stack, lines, pos, new Vec3(x, y, z))) ci.cancel();
    }
}
