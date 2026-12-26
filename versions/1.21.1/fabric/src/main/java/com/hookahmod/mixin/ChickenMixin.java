package com.hookahmod.mixin;

import com.hookahmod.event.ChickenPoopHandler;
import net.minecraft.world.entity.animal.Chicken;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Chicken.class)
abstract class ChickenMixin {
    @Inject(method = "aiStep", at = @At("HEAD"))
    private void hookahmod$beforeEgg(CallbackInfo ci) {
        ChickenPoopHandler.beforeEgg((Chicken) (Object) this);
    }
}
