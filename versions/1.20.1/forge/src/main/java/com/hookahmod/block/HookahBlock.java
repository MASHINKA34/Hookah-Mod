package com.hookahmod.block;

public class HookahBlock extends BaseHookahBlock {
    public HookahBlock(Properties properties) {
        super(properties);
    }

    @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientBlockExtensions> consumer) {
        consumer.accept(new com.hookahmod.client.particle.HookahBreakParticles());
    }
}
