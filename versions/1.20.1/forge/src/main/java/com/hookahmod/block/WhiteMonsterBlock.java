package com.hookahmod.block;

public class WhiteMonsterBlock extends BaseWhiteMonsterBlock {
    public WhiteMonsterBlock(Properties properties) {
        super(properties);
    }

    @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientBlockExtensions> consumer) {
        consumer.accept(new com.hookahmod.client.particle.HookahBreakParticles());
    }
}
