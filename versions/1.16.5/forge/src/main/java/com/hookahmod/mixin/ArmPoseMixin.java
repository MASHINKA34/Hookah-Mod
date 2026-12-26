package com.hookahmod.mixin;

import com.hookahmod.client.ClientSetup;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.util.HandSide;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The Forge development client uses official names. The installed client uses SRG names.
@Mixin(BipedModel.class)
abstract class ArmPoseMixin {
    @Inject(method = {"poseRightArm", "func_241654_b_"}, remap = false, at = @At("TAIL"))
    private void hookahmod$rightArm(LivingEntity entity, CallbackInfo ci) {
        ClientSetup.pose((BipedModel<?>) (Object) this, entity, HandSide.RIGHT);
    }

    @Inject(method = {"poseLeftArm", "func_241655_c_"}, remap = false, at = @At("TAIL"))
    private void hookahmod$leftArm(LivingEntity entity, CallbackInfo ci) {
        ClientSetup.pose((BipedModel<?>) (Object) this, entity, HandSide.LEFT);
    }
}
