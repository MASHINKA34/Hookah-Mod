package com.hookahmod.client;

import net.minecraft.client.renderer.tileentity.ItemStackTileEntityRenderer;
import net.minecraft.item.ItemStack;

final class ForgeMouthpieceRenderer extends ItemStackTileEntityRenderer {
    @Override public void renderByItem(ItemStack stack) {
        HookahMouthpieceRenderer.draw(stack);
    }
}
