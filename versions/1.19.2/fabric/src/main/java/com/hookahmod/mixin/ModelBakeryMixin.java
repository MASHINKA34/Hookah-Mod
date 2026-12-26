package com.hookahmod.mixin;

import com.hookahmod.HookahMod;
import com.hookahmod.client.ObjModels;
import net.minecraft.client.renderer.texture.AtlasSet;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ModelBakery.class)
abstract class ModelBakeryMixin {
    @Shadow private AtlasSet atlasSet;
    @Unique private ObjModels.Loader hookahmod$models;

    @Inject(method = "bake", at = @At("RETURN"), cancellable = true)
    private void hookahmod$bake(ResourceLocation id, ModelState state, CallbackInfoReturnable<BakedModel> ci) {
        if (!id.getNamespace().equals(HookahMod.MOD_ID)) return;
        if (hookahmod$models == null) hookahmod$models = new ObjModels.Loader();
        var original = ci.getReturnValue();
        var model = hookahmod$models.bake(original, id, state, atlasSet);
        if (model != original) ci.setReturnValue(model);
    }
}
