package com.hookahmod.client;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;

/** Projects the low part of a hanging tube onto the actual supporting surface at each sampled column. */
public final class HoseGround {
    private static final double BLEND = 0.065;
    private final BlockGetter world;
    private final Vec3 origin;
    private final Matrix4f relativeTransform;
    private final Vec3 localUp;
    private final double radius;
    private final BlockPos ignored;
    private BlockPos last;
    private VoxelShape shape;

    public HoseGround(BlockGetter world, BlockPos block) {
        this(world, Vec3.atLowerCornerOf(block), null, new Vec3(0, 1, 0), HoseRenderer.RADIUS, block);
    }

    HoseGround(BlockGetter world, Vec3 origin, Matrix4f relativeTransform, Vec3 localUp, double radius, BlockPos ignored) {
        this.world = world;
        this.origin = origin;
        this.relativeTransform = relativeTransform;
        this.localUp = localUp;
        this.radius = radius;
        this.ignored = ignored;
    }

    public Vec3 support(Vec3 local) {
        Vec3 point = origin.add(relativeTransform == null ? local : new Vec3(relativeTransform.transformPosition(local.toVector3f())));
        BlockPos cell = BlockPos.containing(point.x, point.y - radius - BLEND, point.z);
        if (!cell.equals(last)) {
            last = cell;
            BlockState block = world.getBlockState(cell);
            shape = cell.equals(ignored) || block.isAir() ? null : block.getCollisionShape(world, cell);
        }
        if (shape == null || shape.isEmpty()) return local;
        // For the Y axis the two cross-section coordinates in VoxelShape are Z and X.
        double surface = cell.getY() + shape.max(Direction.Axis.Y, point.z - cell.getZ(), point.x - cell.getX());
        double depth = surface + radius + 0.008 - point.y;
        if (depth <= -BLEND || depth > 0.80) return local;
        double lift = depth >= BLEND ? depth : (depth + BLEND) * (depth + BLEND) / (4.0 * BLEND);
        return local.add(localUp.scale(lift));
    }
}
