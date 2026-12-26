package com.hookahmod.mixin;

import com.hookahmod.HookahMod;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
abstract class FurnaceMixin {
    @Inject(method = "canBurn", at = @At("RETURN"), cancellable = true)
    private void hookahmod$requireSpace(Recipe<?> recipe, CallbackInfoReturnable<Boolean> accepted) {
        if (!accepted.getReturnValueZ() || recipe == null || !recipe.getId().getNamespace().equals(HookahMod.MOD_ID)) return;
        var furnace = (Container) this;
        var result = recipe.getResultItem();
        int space = Math.min(furnace.getMaxStackSize(), result.getMaxStackSize()) - furnace.getItem(2).getCount();
        if (space < result.getCount()) {
            HookahMod.LOGGER.debug("Waiting for furnace space recipe={} space={} required={}", recipe.getId(), space, result.getCount());
            accepted.setReturnValue(false);
        }
    }

    // Vanilla copies the full result into an empty slot, but adds just one to an existing stack.
    @Inject(method = "burn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;grow(I)V"))
    private void hookahmod$completeBatch(Recipe<?> recipe, CallbackInfo ci) {
        if (!recipe.getId().getNamespace().equals(HookahMod.MOD_ID)) return;
        int count = recipe.getResultItem().getCount();
        if (count <= 1) return;
        var output = ((Container) this).getItem(2);
        HookahMod.LOGGER.debug("Stacking furnace output recipe={} existing={} adding={}", recipe.getId(), output.getCount(), count);
        output.grow(count - 1);
    }
}
