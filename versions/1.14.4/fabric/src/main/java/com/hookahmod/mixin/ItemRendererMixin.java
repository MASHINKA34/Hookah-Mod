package com.hookahmod.mixin;

import com.hookahmod.client.ObjModels;
import com.hookahmod.client.HookahMouthpieceRenderer;
import com.hookahmod.item.HookahMouthpieceItem;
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
        HookahMouthpieceRenderer.setView(TransformType.GUI);
        return model instanceof ObjModels geometry ? geometry.icon() : model;
    }

    @Inject(method = "renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/client/renderer/block/model/ItemTransforms$TransformType;Z)V", at = @At("HEAD"))
    private void hookahmod$view(ItemStack stack, BakedModel model, TransformType view, boolean left, CallbackInfo ci) {
        if (stack.getItem() instanceof HookahMouthpieceItem) HookahMouthpieceRenderer.setView(view);
    }
}
