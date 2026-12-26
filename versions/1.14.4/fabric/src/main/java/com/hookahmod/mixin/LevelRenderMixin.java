package com.hookahmod.mixin;

import com.hookahmod.client.HookahOutline;
import com.hookahmod.client.legacy.MultiBufferSource;
import com.hookahmod.client.legacy.PoseStack;
import com.hookahmod.client.legacy.RenderType;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
abstract class LevelRenderMixin {
    @Inject(method = "renderHitOutline", at = @At("HEAD"), cancellable = true)
    private void hookahmod$outline(Camera camera, HitResult hit, int mode, CallbackInfo ci) {
        if (!(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK) return;
        try (var buffer = new MultiBufferSource()) {
            if (!HookahOutline.render(new PoseStack(), buffer.getBuffer(RenderType.lines()),
                    block.getBlockPos(), camera.getPosition())) ci.cancel();
        }
    }
}
