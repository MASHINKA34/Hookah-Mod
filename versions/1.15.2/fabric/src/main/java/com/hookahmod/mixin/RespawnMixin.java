package com.hookahmod.mixin;

import com.hookahmod.smoking.IntoxicationState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerList.class)
abstract class RespawnMixin {
    @Inject(method = "respawn", at = @At("RETURN"))
    private void hookahmod$respawn(ServerPlayer previous, DimensionType type, boolean alive, CallbackInfoReturnable<ServerPlayer> cir) {
        IntoxicationState.sync(cir.getReturnValue());
    }
}
