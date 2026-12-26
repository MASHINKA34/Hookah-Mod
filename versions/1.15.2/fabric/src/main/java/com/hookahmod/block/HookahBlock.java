package com.hookahmod.block;

public class HookahBlock extends BaseHookahBlock {
    public HookahBlock(Properties properties) {
        super(properties);
    }
    @Override public int getLightEmission(net.minecraft.world.level.block.state.BlockState state) {
        return state.getValue(HAS_COAL) ? 8 : 0;
    }
}
