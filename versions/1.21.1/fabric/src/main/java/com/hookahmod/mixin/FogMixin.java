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
import net.minecraft.client.multiplayer.ClientLevel;
import com.mojang.blaze3d.systems.RenderSystem;

@Mixin(FogRenderer.class)
abstract class FogMixin {
    @Shadow private static float fogRed;
    @Shadow private static float fogGreen;
    @Shadow private static float fogBlue;

    @Inject(method = "setupColor", at = @At("TAIL"))
    private static void hookahmod$fog(Camera camera, float tick, ClientLevel level, int distance, float darken,
                                      CallbackInfo ci) {
        var color = new ViewportEvent.ComputeFogColor(tick, fogRed, fogGreen, fogBlue);
        TripManager.fogColor(color);
        if (fogRed == color.getRed() && fogGreen == color.getGreen() && fogBlue == color.getBlue()) return;
        fogRed = color.getRed();
        fogGreen = color.getGreen();
        fogBlue = color.getBlue();
        RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0);
    }
}
