package com.hookahmod.block;

public class HookahBlock extends BaseHookahBlock {
    public HookahBlock(Properties properties) {
        super(properties);
    }

    @Override public int getLightValue(net.minecraft.block.BlockState state, net.minecraft.world.IBlockReader world,
                                       net.minecraft.util.math.BlockPos pos) {
        return state.getValue(HAS_COAL) ? 8 : 0;
    }

    @Override public boolean addDestroyEffects(net.minecraft.block.BlockState state, net.minecraft.world.World level, net.minecraft.util.math.BlockPos pos, net.minecraft.client.particle.ParticleManager particles) {
        return com.hookahmod.client.particle.HookahBreakParticles.addDestroyEffects(state, level, pos, particles);
    }
}
