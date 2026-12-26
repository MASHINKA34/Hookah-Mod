package com.hookahmod.mixin;

import com.hookahmod.client.HookahMouthpieceRenderer;
import com.hookahmod.item.HookahMouthpieceItem;
import net.minecraft.client.renderer.EntityBlockRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityBlockRenderer.class)
abstract class MouthpieceMixin {
    @Inject(method = "renderByItem", at = @At("HEAD"), cancellable = true)
    private void hookahmod$render(ItemStack stack, CallbackInfo ci) {
        if (stack.getItem() instanceof HookahMouthpieceItem) {
            HookahMouthpieceRenderer.draw(stack);
            ci.cancel();
        }
    }
}
