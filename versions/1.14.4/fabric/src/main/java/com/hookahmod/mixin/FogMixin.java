package com.hookahmod.mixin;

import com.hookahmod.client.ViewportEvent;
import com.hookahmod.client.trip.TripManager;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.renderer.FogRenderer;
import com.mojang.blaze3d.platform.GlStateManager;

@Mixin(FogRenderer.class)
abstract class FogMixin {
    @Shadow private float fogRed;
    @Shadow private float fogGreen;
    @Shadow private float fogBlue;

    @Inject(method = "setupClearColor", at = @At("TAIL"))
    private void hookahmod$fog(Camera camera, float tick, CallbackInfo ci) {
        var color = new ViewportEvent.ComputeFogColor(tick, fogRed, fogGreen, fogBlue);
        TripManager.fogColor(color);
        if (fogRed == color.getRed() && fogGreen == color.getGreen() && fogBlue == color.getBlue()) return;
        fogRed = color.getRed();
        fogGreen = color.getGreen();
        fogBlue = color.getBlue();
        GlStateManager.clearColor(fogRed, fogGreen, fogBlue, 0);
    }
}
