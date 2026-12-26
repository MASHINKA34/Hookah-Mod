package com.hookahmod.client;

import com.hookahmod.block.HookahBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.phys.AABB;

interface HookahRenderBounds extends BlockEntityRenderer<HookahBlockEntity> {
    @Override
    default AABB getRenderBoundingBox(HookahBlockEntity be) {
        // The hose and coals can extend well outside the block cell.
        return new AABB(be.getBlockPos()).inflate(Math.max(2.0, be.getHoseType().getMaxLength() + 1.0));
    }
}
