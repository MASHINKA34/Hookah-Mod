package com.hookahmod.mixin;

import com.hookahmod.event.PlayerChanges;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class PlayerDeathMixin {
    @Inject(method = "die", at = @At("TAIL"))
    private void hookahmod$afterDeath(DamageSource cause, CallbackInfo ci) {
        PlayerChanges.died((ServerPlayer) (Object) this);
    }
}
