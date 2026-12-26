package com.hookahmod.mixin;

import com.hookahmod.client.ClientSetup;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class GuiMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void hookahmod$renderMeterAndTrips(GuiGraphics graphics, DeltaTracker timer, CallbackInfo callback) {
        ClientSetup.renderHud(graphics, timer);
    }
}
