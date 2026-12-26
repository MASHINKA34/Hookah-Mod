package com.hookahmod.mixin;

import com.hookahmod.client.MouthpieceAttachment;
import com.hookahmod.client.legacy.PoseStack;
import com.hookahmod.client.trip.HashishTripManager;
import com.hookahmod.client.trip.TripManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class WorldRenderMixin {
    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void hookahmod$begin(float delta, long time, CallbackInfo ci) {
        HashishTripManager.updateFrame(delta);
    }

    @Inject(method = "render(FJ)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderWorldBounds(Lnet/minecraft/client/Camera;F)V"))
    private void hookahmod$end(float delta, long time, CallbackInfo ci) {
        TripManager.render(new PoseStack(), Minecraft.getInstance().gameRenderer.getMainCamera());
        MouthpieceAttachment.afterWorld(PoseStack.projection());
    }
}
