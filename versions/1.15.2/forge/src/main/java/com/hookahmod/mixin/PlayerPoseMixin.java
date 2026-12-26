package com.hookahmod.mixin;

import com.hookahmod.HookahMod;
import com.hookahmod.effect.ModMobEffects;
import net.minecraft.entity.Pose;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
abstract class PlayerPoseMixin {
    @Inject(method = {"updatePlayerPose", "func_213832_dB"}, remap = false, at = @At("HEAD"), cancellable = true)
    private void hookahmod$tripPose(CallbackInfo ci) {
        var player = (PlayerEntity) (Object) this;
        if (!player.hasEffect(ModMobEffects.PALPALYCH_TRIP.get())) return;
        if (player.getPose() != Pose.SWIMMING) {
            HookahMod.LOGGER.debug("Applying trip pose uuid={}", player.getUUID());
            player.setPose(Pose.SWIMMING);
        }
        ci.cancel();
    }
}
