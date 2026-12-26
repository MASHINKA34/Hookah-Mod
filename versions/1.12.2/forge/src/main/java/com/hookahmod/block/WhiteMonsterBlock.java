package com.hookahmod.block;

import com.hookahmod.HookahMod;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.item.Item;

import java.util.Random;

public final class WhiteMonsterBlock extends ShapedBlock {
    public static final PropertyInteger COUNT = PropertyInteger.create("count", 1, 3);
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

    private static net.minecraft.util.math.Vec3d[][] can(double centerX, double centerZ) {
        double height = PROFILE[PROFILE.length - 1][0];
        net.minecraft.util.math.Vec3d[][] rings = new net.minecraft.util.math.Vec3d[PROFILE.length][SIDES];
        for (int i = 0; i < SIDES; i++) {
            double angle = 2 * Math.PI * i / SIDES;
            double x = Math.cos(angle), z = Math.sin(angle);
            for (int j = 0; j < PROFILE.length; j++) {
                double radius = PROFILE[j][1] / height;
                rings[j][i] = new net.minecraft.util.math.Vec3d(centerX / 16 + radius * x, PROFILE[j][0] / height, centerZ / 16 + radius * z);
            }
        }
        return rings;
    }

    public WhiteMonsterBlock() {
        super(MapColor.QUARTZ, 0.3F);
        setDefaultState(blockState.getBaseState().withProperty(COUNT, 1));
    }

    @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, COUNT); }
    @Override public int getMetaFromState(IBlockState state) { return state.getValue(COUNT) - 1; }
    @Override public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(COUNT, Math.min(2, meta & 3) + 1);
    }

    @Override public int quantityDropped(IBlockState state, int fortune, Random random) { return state.getValue(COUNT); }
    @Override HookahShape.CellShape shape(IBlockState state, IBlockAccess level, BlockPos pos) { return geometry(state).lower(); }

    @Override public boolean onBlockActivated(World level, BlockPos pos, IBlockState state, EntityPlayer player,
                                              EnumHand hand, EnumFacing face, float x, float y, float z) {
        ItemStack held = player.getHeldItem(hand);
        int count = state.getValue(COUNT);
        if (count >= 3 || player.isSneaking() || held.getItem() != Item.getItemFromBlock(this)
                || !level.isBlockModifiable(player, pos) || !player.canPlayerEdit(pos, face, held)) return false;
        if (!level.isRemote && level.setBlockState(pos, state.withProperty(COUNT, count + 1), 3)) {
            if (!player.isCreative()) held.shrink(1);
            HookahMod.LOGGER.debug("Stacked drink player={} pos={} count={}", player.getUniqueID(), pos, count + 1);
        }
        return true;
    }

    public static HookahShape geometry(IBlockState state) {
        return switch (state.getValue(COUNT)) {
            case 2 -> TWO;
            case 3 -> THREE;
            default -> ONE;
        };
    }
}
