package com.hookahmod.mixin;

import com.hookahmod.client.ViewportEvent;
import com.hookahmod.client.trip.HashishTripManager;
import com.hookahmod.client.trip.TripManager;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;

@Mixin(Camera.class)
abstract class CameraMixin {
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "setup", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Camera;xRot:F", ordinal = 0))
    private void hookahmod$rotate(BlockGetter level, Entity entity, boolean detached, boolean mirror,
                                  float tick, CallbackInfo ci) {
        Camera camera = (Camera) (Object) this;
        var angles = new ViewportEvent.ComputeCameraAngles(tick, camera.getYRot(), camera.getXRot(), 0);
        TripManager.cameraAngles(angles);
        HashishTripManager.cameraAngles(angles);
        if (angles.getYaw() != camera.getYRot() || angles.getPitch() != camera.getXRot()) {
            setRotation(angles.getYaw(), angles.getPitch());
        }
        if (angles.getRoll() != 0) com.mojang.blaze3d.platform.GlStateManager.rotatef(angles.getRoll(), 0, 0, 1);
    }
}
