package com.hookahmod.mixin;

import com.hookahmod.client.ViewportEvent;
import com.hookahmod.client.trip.HashishTripManager;
import com.hookahmod.client.trip.TripManager;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.renderer.GameRenderer;

@Mixin(GameRenderer.class)
abstract class FovMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void hookahmod$fov(Camera camera, float tick, boolean dynamic, CallbackInfoReturnable<Double> ci) {
        var fov = new ViewportEvent.ComputeFov(tick, ci.getReturnValue());
        TripManager.computeFov(fov);
        HashishTripManager.computeFov(fov);
        if (fov.getFOV() != ci.getReturnValue()) ci.setReturnValue(fov.getFOV());
    }
}
