package com.hookahmod.item;

import com.hookahmod.HookahMod;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// ClipContext.Fluid.WATER is only available from 1.18.2.
final class WaterClip extends ClipContext {
    WaterClip(Vec3 from, Vec3 to, Entity smoker) {
        super(from, to, Block.OUTLINE, Fluid.NONE, smoker);
        HookahMod.LOGGER.debug("Tracing water target player={} from={} to={}", smoker.getUUID(), from, to);
    }

    @Override public VoxelShape getFluidShape(FluidState state, BlockGetter level, BlockPos pos) {
        return state.is(FluidTags.WATER) ? state.getShape(level, pos) : Shapes.empty();
    }
}
