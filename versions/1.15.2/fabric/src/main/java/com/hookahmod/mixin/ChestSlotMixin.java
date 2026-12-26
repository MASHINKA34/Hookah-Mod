package com.hookahmod.mixin;

import com.hookahmod.event.PlayerChanges;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
abstract class ChestSlotMixin {
    @Shadow @Final private NonNullList<ItemStack> lastArmorItemStacks;

    // Compare before vanilla replaces its armor snapshot inside tick().
    @Inject(method = "tick", at = @At("HEAD"))
    private void hookahmod$equipment(CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayer player)) return;
        var slot = EquipmentSlot.CHEST;
        var equipped = player.getItemBySlot(slot);
        if (!ItemStack.matches(lastArmorItemStacks.get(slot.getIndex()), equipped)) {
            PlayerChanges.changedChest(player, equipped);
        }
    }
}
