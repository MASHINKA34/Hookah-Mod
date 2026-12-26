package com.hookahmod.mixin;

import com.hookahmod.client.particle.HookahBreakParticles;
import com.hookahmod.registry.ModBlocks;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
abstract class ParticleEngineMixin {
    @Shadow protected ClientLevel level;
    @Unique private static final HookahBreakParticles hookahmod$effects = new HookahBreakParticles();

    @Inject(method = "destroy", at = @At("HEAD"), cancellable = true)
    private void hookahmod$destroy(BlockPos pos, BlockState state, CallbackInfo callback) {
        if (state.is(ModBlocks.HOOKAH.get()) || state.is(ModBlocks.HOOKAH_UPPER.get())
                || state.is(ModBlocks.WHITE_MONSTER.get()) || state.is(ModBlocks.EMPTY_WHITE_MONSTER.get())) {
            if (hookahmod$effects.addDestroyEffects(state, level, pos, (ParticleEngine) (Object) this)) {
                callback.cancel();
            }
        }
    }
}
