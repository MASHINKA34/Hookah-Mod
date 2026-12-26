package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.block.HookahBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;

abstract class HookahRenderBounds extends BlockEntityRenderer<HookahBlockEntity> {
    HookahRenderBounds(BlockEntityRenderDispatcher dispatcher) {
        super(dispatcher);
        HookahMod.LOGGER.debug("Initialized renderer for Fabric hookah block entities");
    }

    public abstract int getViewDistance();

    @Override public boolean shouldRenderOffScreen(HookahBlockEntity hookah) {
        return true;
    }
}
