package com.hookahmod;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DimensionType;

/** The session registry keeps the owning dimension alongside each immutable position. */
public record GlobalPos(DimensionType dimension, BlockPos pos) {
    public static GlobalPos of(DimensionType dimension, BlockPos pos) {
        return new GlobalPos(dimension, pos.toImmutable());
    }
}
