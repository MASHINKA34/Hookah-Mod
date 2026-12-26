package com.hookahmod.mixin;

import com.hookahmod.effect.ModMobEffects;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class PlayerPoseMixin {
    @Inject(method = "updatePlayerPose", at = @At("HEAD"), cancellable = true)
    private void hookahmod$tripPose(CallbackInfo ci) {
        var player = (Player) (Object) this;
        if (player.hasEffect(ModMobEffects.PALPALYCH_TRIP.get())) {
            player.setPose(Pose.SWIMMING);
            ci.cancel();
        }
    }
}
