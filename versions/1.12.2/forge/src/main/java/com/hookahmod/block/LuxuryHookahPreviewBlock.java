package com.hookahmod.block;

import com.hookahmod.registry.ModItems;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.List;

public final class LuxuryHookahPreviewBlock extends HookahBlock {
    private static final HookahShape.CellShape PREVIEW = new HookahShape.CellShape(List.of(
            box(-0.5, 0, -0.5, 16.5, 12, 16.5), box(4, 12, 4, 12, 34, 12), box(2, 34, 2, 14, 43, 14)), 0, List.of());

    public LuxuryHookahPreviewBlock() { setLightLevel(6F / 15); }

    private static AxisAlignedBB box(double x, double y, double z, double dx, double dy, double dz) {
        return new AxisAlignedBB(x / 16, y / 16, z / 16, dx / 16, dy / 16, dz / 16);
    }

    @Override HookahShape.CellShape shape(IBlockState state, IBlockAccess level, BlockPos pos) { return PREVIEW; }
    @Override public RayTraceResult collisionRayTrace(IBlockState state, World level, BlockPos pos, Vec3d from, Vec3d to) {
        RayTraceResult closest = null;
        for (var box : PREVIEW.boxes()) {
            var hit = rayTrace(pos, from, to, box);
            if (hit != null && (closest == null || from.squareDistanceTo(hit.hitVec) < from.squareDistanceTo(closest.hitVec))) {
                closest = hit;
            }
        }
        return closest;
    }

    @Override public boolean supportsWearing() { return false; }
    @Override public boolean hasDynamicParts() { return false; }
    @Override public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.TRANSLUCENT; }
    @Override protected ItemStack stackForState(IBlockState state) { return new ItemStack(ModItems.LUXURY_HOOKAH_PREVIEW.get()); }
}
