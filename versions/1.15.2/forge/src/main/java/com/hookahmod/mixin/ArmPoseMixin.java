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
    @Inject(method = {"setupAnim(Lnet/minecraft/entity/LivingEntity;FFFFF)V",
            "func_225597_a_(Lnet/minecraft/entity/LivingEntity;FFFFF)V"}, remap = false, at = @At("TAIL"))
    private void hookahmod$pose(LivingEntity entity, float limb, float stride, float time, float yaw, float pitch, CallbackInfo ci) {
        ClientSetup.pose((BipedModel<?>) (Object) this, entity, HandSide.RIGHT);
        ClientSetup.pose((BipedModel<?>) (Object) this, entity, HandSide.LEFT);
    }
}
