package com.hookahmod.client;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;
import net.minecraft.block.state.IBlockState;

import net.minecraft.util.math.AxisAlignedBB;
import org.joml.Matrix4f;

/** Projects the low part of a hanging tube onto the actual supporting surface at each sampled column. */
public final class HoseGround {
    private static final double BLEND = 0.065;
    private final IBlockAccess world;
    private final net.minecraft.util.math.Vec3d origin;
    private final Matrix4f relativeTransform;
    private final net.minecraft.util.math.Vec3d localUp;
    private final double radius;
    private final BlockPos ignored;
    private BlockPos last;
    private AxisAlignedBB shape;

    public HoseGround(IBlockAccess world, BlockPos block) {
        this(world, new net.minecraft.util.math.Vec3d(block), null, new net.minecraft.util.math.Vec3d(0, 1, 0), HoseRenderer.RADIUS, block);
    }

    HoseGround(IBlockAccess world, net.minecraft.util.math.Vec3d origin, Matrix4f relativeTransform, net.minecraft.util.math.Vec3d localUp, double radius, BlockPos ignored) {
        this.world = world;
        this.origin = origin;
        this.relativeTransform = relativeTransform;
        this.localUp = localUp;
        this.radius = radius;
        this.ignored = ignored;
    }

    public net.minecraft.util.math.Vec3d support(net.minecraft.util.math.Vec3d local) {
        net.minecraft.util.math.Vec3d point = origin.add(relativeTransform == null ? local : LegacyTransforms.point(relativeTransform.transformPosition(LegacyTransforms.vector(local))));
        BlockPos cell = new BlockPos(point.x, point.y - radius - BLEND, point.z);
        if (!cell.equals(last)) {
            last = cell;
            IBlockState block = world.getBlockState(cell);
            shape = cell.equals(ignored) || block.getBlock().isAir(block, world, cell) ? null : block.getCollisionBoundingBox(world, cell);
        }
        if (shape == null || point.x - cell.getX() < shape.minX || point.x - cell.getX() > shape.maxX
                || point.z - cell.getZ() < shape.minZ || point.z - cell.getZ() > shape.maxZ) return local;
        double surface = cell.getY() + shape.maxY;
        double depth = surface + radius + 0.008 - point.y;
        if (depth <= -BLEND || depth > 0.80) return local;
        double lift = depth >= BLEND ? depth : (depth + BLEND) * (depth + BLEND) / (4.0 * BLEND);
        return local.add(localUp.scale(lift));
    }
}
