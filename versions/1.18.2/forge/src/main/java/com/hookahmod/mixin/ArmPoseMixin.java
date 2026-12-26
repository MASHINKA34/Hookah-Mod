package com.hookahmod.mixin;

import com.hookahmod.client.ClientSetup;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The Forge development client uses official names. The installed client uses SRG names.
@Mixin(HumanoidModel.class)
abstract class ArmPoseMixin {
    @Inject(method = {"poseRightArm", "m_102875_"}, remap = false, at = @At("TAIL"))
    private void hookahmod$rightArm(LivingEntity entity, CallbackInfo ci) {
        ClientSetup.pose((HumanoidModel<?>) (Object) this, entity, HumanoidArm.RIGHT);
    }

    @Inject(method = {"poseLeftArm", "m_102878_"}, remap = false, at = @At("TAIL"))
    private void hookahmod$leftArm(LivingEntity entity, CallbackInfo ci) {
        ClientSetup.pose((HumanoidModel<?>) (Object) this, entity, HumanoidArm.LEFT);
    }
}
