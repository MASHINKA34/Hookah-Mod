package com.hookahmod.mixin;

import com.hookahmod.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.inventory.BrewingStandMenu$PotionSlot")
abstract class BrewingBottleSlotMixin {
    @Inject(method = "mayPlaceItem", at = @At("HEAD"), cancellable = true)
    private static void hookahmod$allowSweetWater(ItemStack bottle, CallbackInfoReturnable<Boolean> ci) {
        if (bottle.is(ModItems.SWEET_WATER.get())) ci.setReturnValue(true);
    }
}
