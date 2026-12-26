package com.hookahmod.mixin;

import com.hookahmod.event.PlayerChanges;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(LivingEntity.class)
abstract class ChestSlotMixin {
    @Inject(method = "handleEquipmentChanges", at = @At("TAIL"))
    private void hookahmod$afterEquipment(Map<EquipmentSlot, ItemStack> changes, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player && changes.containsKey(EquipmentSlot.CHEST)) {
            PlayerChanges.changedChest(player, changes.get(EquipmentSlot.CHEST));
        }
    }
}
