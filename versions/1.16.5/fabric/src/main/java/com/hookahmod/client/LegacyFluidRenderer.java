package com.hookahmod.client;

import com.hookahmod.HookahMod;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

final class LegacyFluidRenderer implements FluidRenderHandler {
    private final int tint;

    private LegacyFluidRenderer(int tint) { this.tint = tint; }

    static void register(Fluid source, Fluid flowing, int tint) {
        var handler = new LegacyFluidRenderer(tint);
        FluidRenderHandlerRegistry.INSTANCE.register(source, handler);
        FluidRenderHandlerRegistry.INSTANCE.register(flowing, handler);
        HookahMod.LOGGER.debug("Registered water textures source={} flowing={} tint={}", source, flowing, tint);
    }

    @Override public TextureAtlasSprite[] getFluidSprites(BlockAndTintGetter level, BlockPos pos, FluidState state) {
        return FluidRenderHandlerRegistry.INSTANCE.get(Fluids.WATER).getFluidSprites(level, pos, state);
    }

    @Override public int getFluidColor(BlockAndTintGetter level, BlockPos pos, FluidState state) {
        return tint;
    }
}
