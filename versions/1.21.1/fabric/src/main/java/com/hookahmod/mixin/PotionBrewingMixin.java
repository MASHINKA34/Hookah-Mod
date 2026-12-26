package com.hookahmod.mixin;

import com.hookahmod.HookahMod;
import com.hookahmod.event.ServerEvents;
import com.hookahmod.recipe.WaterBottleRecipe;
import com.hookahmod.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PotionBrewing.class)
abstract class PotionBrewingMixin {
    @Unique
    private static Item hookahmod$result(ItemStack bottle, ItemStack ingredient) {
        if (bottle.getCount() != 1) return null;
        if (ingredient.is(Items.SUGAR) && WaterBottleRecipe.water(bottle)) return ModItems.SWEET_WATER.get();
        if (bottle.is(ModItems.SWEET_WATER.get()) && ingredient.is(ServerEvents.coffeeIngredient())) {
            return ModItems.WHITE_MONSTER.get();
        }
        return null;
    }

    @Inject(method = "isIngredient", at = @At("HEAD"), cancellable = true)
    private void hookahmod$ingredient(ItemStack ingredient, CallbackInfoReturnable<Boolean> ci) {
        if (ingredient.is(ServerEvents.coffeeIngredient())) ci.setReturnValue(true);
    }

    @Inject(method = "hasMix", at = @At("HEAD"), cancellable = true)
    private void hookahmod$hasMix(ItemStack bottle, ItemStack ingredient, CallbackInfoReturnable<Boolean> ci) {
        if (hookahmod$result(bottle, ingredient) != null) ci.setReturnValue(true);
    }

    @Inject(method = "mix", at = @At("HEAD"), cancellable = true)
    private void hookahmod$mix(ItemStack ingredient, ItemStack bottle, CallbackInfoReturnable<ItemStack> ci) {
        Item result = hookahmod$result(bottle, ingredient);
        if (result != null) {
            HookahMod.LOGGER.debug("Brewing Fabric drink ingredient={} bottle={} result={}", ingredient, bottle, result);
            ci.setReturnValue(new ItemStack(result));
        }
    }
}
