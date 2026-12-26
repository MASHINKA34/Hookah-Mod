package com.hookahmod.client;

import com.hookahmod.block.HookahBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;

interface HookahRenderBounds extends BlockEntityRenderer<HookahBlockEntity> {
    @Override
    default boolean shouldRenderOffScreen(HookahBlockEntity be) {
        // Keep the hose visible when the block cell leaves the frustum.
        // The renderer still enforces the normal distance limit.
        return true;
    }
}
