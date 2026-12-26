package com.hookahmod.block;

import com.hookahmod.HookahMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WhiteMonsterBlock extends Block {

    public static final IntegerProperty COUNT = IntegerProperty.create("count", 1, 3);
    // Outer rings of can.obj (height, radius). Placed models scale 11 model pixels to one block.
    private static final double[][] PROFILE = {
            {0, 2}, {0.12, 2.03}, {0.34, 2.17}, {0.64, 2.25}, {9.56, 2.25},
            {9.89, 2.16}, {10.35, 1.87}, {10.51, 1.87}, {10.61, 2.065}, {10.88, 2.105}, {11, 2}
    };
    private static final int SIDES = 16;
    private static final HookahShape ONE;
    private static final HookahShape TWO;
    private static final HookahShape THREE;

    static {
        long start = System.nanoTime();
        HookahMod.LOGGER.debug("Preparing White Monster outlines and collision sides={} rings={}", SIDES, PROFILE.length);
        try {
            ONE = HookahShape.fromRings(can(8, 8));
            TWO = HookahShape.fromRings(can(4.5, 8), can(11.5, 8));
            THREE = HookahShape.fromRings(can(4.25, 10.75), can(11.75, 10.75), can(8, 4.25));
            HookahMod.LOGGER.debug("Prepared White Monster outlines and collision counts=1,2,3 durationMs={}",
                    (System.nanoTime() - start) / 1_000_000);
        } catch (RuntimeException error) {
            HookahMod.LOGGER.error("Could not prepare White Monster shapes sides={} rings={}", SIDES, PROFILE.length, error);
            throw error;
        }
    }

    private static Vec3[][] can(double centerX, double centerZ) {
        double height = PROFILE[PROFILE.length - 1][0];
        Vec3[][] rings = new Vec3[PROFILE.length][SIDES];
        for (int i = 0; i < SIDES; i++) {
            double angle = 2 * Math.PI * i / SIDES;
            double x = Math.cos(angle), z = Math.sin(angle);
            for (int j = 0; j < PROFILE.length; j++) {
                double radius = PROFILE[j][1] / height;
                rings[j][i] = new Vec3(centerX / 16 + radius * x, PROFILE[j][0] / height, centerZ / 16 + radius * z);
            }
        }
        return rings;
    }

    public WhiteMonsterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(COUNT, 1));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = context.getLevel().getBlockState(context.getClickedPos());
        if (state.is(this)) {
            return state.setValue(COUNT, Math.min(3, state.getValue(COUNT) + 1));
        }
        return defaultBlockState();
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return (!context.isSecondaryUseActive()
                && context.getItemInHand().is(asItem())
                && state.getValue(COUNT) < 3)
                || super.canBeReplaced(state, context);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(COUNT);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return geometry(state).lower();
    }

    public static HookahShape geometry(BlockState state) {
        return switch (state.getValue(COUNT)) {
            case 2 -> TWO;
            case 3 -> THREE;
            default -> ONE;
        };
    }
    @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientBlockExtensions> consumer) {
        consumer.accept(new com.hookahmod.client.particle.HookahBreakParticles());
    }
}
