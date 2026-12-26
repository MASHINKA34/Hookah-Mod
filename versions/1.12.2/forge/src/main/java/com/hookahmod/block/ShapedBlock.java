package com.hookahmod.block;

import com.hookahmod.client.particle.HookahBreakParticles;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

abstract class ShapedBlock extends Block {
    ShapedBlock(MapColor color, float hardness) {
        super(Material.IRON, color);
        setHardness(hardness);
        setSoundType(SoundType.METAL);
        setLightOpacity(0);
    }

    @Override public boolean isFullCube(IBlockState state) { return false; }
    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public BlockFaceShape getBlockFaceShape(IBlockAccess level, IBlockState state, BlockPos pos, EnumFacing side) {
        return BlockFaceShape.UNDEFINED;
    }

    abstract HookahShape.CellShape shape(IBlockState state, IBlockAccess level, BlockPos pos);

    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
        return shape(state, level, pos).bounds();
    }

    @Override public void addCollisionBoxToList(IBlockState state, World level, BlockPos pos, AxisAlignedBB mask,
                                                List<AxisAlignedBB> collisions, Entity entity, boolean actual) {
        for (var box : shape(state, level, pos).boxes()) addCollisionBoxToList(pos, mask, collisions, box);
    }

    @Override public RayTraceResult collisionRayTrace(IBlockState state, World level, BlockPos pos, Vec3d from, Vec3d to) {
        return shape(state, level, pos).clip(from, to, pos);
    }

    @SideOnly(Side.CLIENT)
    @Override public boolean addDestroyEffects(World level, BlockPos pos, ParticleManager particles) {
        return HookahBreakParticles.addDestroyEffects(level.getBlockState(pos), level, pos, particles);
    }
}
