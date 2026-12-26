package com.hookahmod.mixin;

import com.hookahmod.client.ClientSetup;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
abstract class ArmPoseMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At("TAIL"))
    private void hookahmod$pose(LivingEntity entity, float limb, float stride, float time, float yaw, float pitch, float scale, CallbackInfo ci) {
        ClientSetup.pose((HumanoidModel<?>) (Object) this, entity, HumanoidArm.RIGHT);
        ClientSetup.pose((HumanoidModel<?>) (Object) this, entity, HumanoidArm.LEFT);
    }
}
