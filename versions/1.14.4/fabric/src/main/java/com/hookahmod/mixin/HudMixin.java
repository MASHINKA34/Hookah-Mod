package com.hookahmod.mixin;

import com.hookahmod.client.ClientSetup;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class HudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void hookahmod$hud(float tick, CallbackInfo ci) {
        ClientSetup.renderHud(tick);
    }
}
