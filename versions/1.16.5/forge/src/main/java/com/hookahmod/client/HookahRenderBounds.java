package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.block.HookahBlockEntity;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;

abstract class HookahRenderBounds extends TileEntityRenderer<HookahBlockEntity> {
    HookahRenderBounds(TileEntityRendererDispatcher dispatcher) {
        super(dispatcher);
        HookahMod.LOGGER.debug("Initialized renderer for hookah tile entities");
    }

    public abstract int getViewDistance();

    @Override public boolean shouldRenderOffScreen(HookahBlockEntity hookah) {
        return true;
    }
}
