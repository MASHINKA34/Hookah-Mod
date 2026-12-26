package com.hookahmod.mixin;

import com.hookahmod.event.PlayerChanges;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
abstract class WorldChangeMixin {
    @Inject(method = "changeDimension", at = @At("RETURN"))
    private void hookahmod$leave(DimensionType type, CallbackInfoReturnable<Entity> cir) {
        if (cir.getReturnValue() instanceof ServerPlayer player) PlayerChanges.changedWorld(player);
    }
}
