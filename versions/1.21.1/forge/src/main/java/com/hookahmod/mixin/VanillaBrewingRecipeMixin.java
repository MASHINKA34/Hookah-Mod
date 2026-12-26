package com.hookahmod.mixin;

import com.hookahmod.HookahMod;
import com.hookahmod.recipe.WaterBottleRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.brewing.VanillaBrewingRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = VanillaBrewingRecipe.class, remap = false)
abstract class VanillaBrewingRecipeMixin {
    // Forge 52 always places this recipe before recipes registered by mods.
    // Yield only a plain water bottle so the registered sweet water recipe runs.
    @Inject(method = "getOutput", at = @At("HEAD"), cancellable = true)
    private void hookahmod$allowSweetWater(ItemStack input, ItemStack ingredient, CallbackInfoReturnable<ItemStack> result) {
        if (input.getCount() == 1 && ingredient.is(Items.SUGAR) && WaterBottleRecipe.water(input)) {
            HookahMod.LOGGER.debug("Deferring vanilla water and sugar brewing to the sweet water recipe");
            result.setReturnValue(ItemStack.EMPTY);
        }
    }
}
