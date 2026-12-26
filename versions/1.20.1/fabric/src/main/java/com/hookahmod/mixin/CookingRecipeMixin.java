package com.hookahmod.mixin;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.hookahmod.HookahMod;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.SimpleCookingSerializer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** This version reads the result as an item id but already sends a full stack to clients. */
@Mixin(SimpleCookingSerializer.class)
abstract class CookingRecipeMixin {
    @Inject(method = "fromJson(Lnet/minecraft/resources/ResourceLocation;Lcom/google/gson/JsonObject;)Lnet/minecraft/world/item/crafting/AbstractCookingRecipe;",
            at = @At("RETURN"))
    private void hookahmod$readCount(ResourceLocation id, JsonObject json, CallbackInfoReturnable<AbstractCookingRecipe> result) {
        if (!id.getNamespace().equals(HookahMod.MOD_ID) || !json.has("hookahmod:count")) return;
        var stack = result.getReturnValue().getResultItem(RegistryAccess.EMPTY);
        int count = GsonHelper.getAsInt(json, "hookahmod:count");
        if (count < 1 || count > stack.getMaxStackSize()) {
            throw new JsonSyntaxException("Invalid output count " + count + " for " + id);
        }
        stack.setCount(count);
        HookahMod.LOGGER.debug("Loaded cooking recipe={} result={} count={}", id, stack.getItem(), count);
    }
}
