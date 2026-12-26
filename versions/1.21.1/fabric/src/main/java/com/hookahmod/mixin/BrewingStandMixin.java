package com.hookahmod.mixin;

import com.hookahmod.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BrewingStandBlockEntity.class)
abstract class BrewingStandMixin {
    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void hookahmod$insertSweetWater(int slot, ItemStack bottle, CallbackInfoReturnable<Boolean> ci) {
        if (slot >= 0 && slot < 3 && bottle.is(ModItems.SWEET_WATER.get())) {
            ci.setReturnValue(((BrewingStandBlockEntity) (Object) this).getItem(slot).isEmpty());
        }
    }
}
