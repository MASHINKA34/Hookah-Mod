package com.hookahmod.client;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

@FunctionalInterface
public interface BreakEffects {
    boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine manager);
}
