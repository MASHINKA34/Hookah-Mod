package com.hookahmod.mixin;

import com.hookahmod.client.ObjModels;
import com.hookahmod.client.HookahMouthpieceRenderer;
import com.hookahmod.item.HookahMouthpieceItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemRenderer.class)
abstract class ItemRendererMixin {
    @ModifyVariable(method = "renderGuiItem(Lnet/minecraft/world/item/ItemStack;IILnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At("HEAD"), argsOnly = true)
    private BakedModel hookahmod$inventoryIcon(BakedModel model) {
        return model instanceof ObjModels geometry ? geometry.icon() : model;
    }
    @Inject(method = "render", at = @At("HEAD"))
    private void hookahmod$view(ItemStack stack, TransformType view, boolean left, PoseStack matrices,
                                MultiBufferSource buffers, int light, int overlay, BakedModel model, CallbackInfo ci) {
        if (stack.getItem() instanceof HookahMouthpieceItem) HookahMouthpieceRenderer.setView(view);
    }
}
