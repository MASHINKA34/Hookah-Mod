package com.hookahmod.mixin;

import com.hookahmod.HookahMod;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
abstract class FurnaceMixin {
    @Inject(method = "canBurn", at = @At("RETURN"), cancellable = true)
    private static void hookahmod$requireSpace(RegistryAccess access, Recipe<?> recipe, NonNullList<ItemStack> slots,
                                               int limit, CallbackInfoReturnable<Boolean> accepted) {
        if (!accepted.getReturnValueZ() || recipe == null || !recipe.getId().getNamespace().equals(HookahMod.MOD_ID)) return;
        var result = recipe.getResultItem(access);
        int space = Math.min(limit, result.getMaxStackSize()) - slots.get(2).getCount();
        if (space < result.getCount()) {
            HookahMod.LOGGER.debug("Waiting for furnace space recipe={} space={} required={}", recipe.getId(), space, result.getCount());
            accepted.setReturnValue(false);
        }
    }

    // The empty slot branch already copies the entire stack. Existing stacks grow by one in vanilla.
    @Inject(method = "burn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;grow(I)V"))
    private static void hookahmod$completeBatch(RegistryAccess access, Recipe<?> recipe, NonNullList<ItemStack> slots,
                                                int limit, CallbackInfoReturnable<Boolean> success) {
        if (!recipe.getId().getNamespace().equals(HookahMod.MOD_ID)) return;
        int count = recipe.getResultItem(access).getCount();
        if (count <= 1) return;
        HookahMod.LOGGER.debug("Stacking furnace output recipe={} existing={} adding={}", recipe.getId(), slots.get(2).getCount(), count);
        slots.get(2).grow(count - 1);
    }
}
