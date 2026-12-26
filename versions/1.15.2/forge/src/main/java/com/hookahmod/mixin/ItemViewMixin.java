package com.hookahmod.mixin;

import com.hookahmod.client.LegacyMouthpieceRenderer;
import com.hookahmod.item.HookahMouthpieceItem;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.model.IBakedModel;
import net.minecraft.client.renderer.model.ItemCameraTransforms.TransformType;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
abstract class ItemViewMixin {
    @Inject(method = {"render", "func_229111_a_"}, remap = false, at = @At("HEAD"))
    private void hookahmod$view(ItemStack stack, TransformType view, boolean left, MatrixStack matrices,
                                IRenderTypeBuffer buffers, int light, int overlay, IBakedModel model, CallbackInfo ci) {
        if (stack.getItem() instanceof HookahMouthpieceItem) LegacyMouthpieceRenderer.setView(view);
    }
}
