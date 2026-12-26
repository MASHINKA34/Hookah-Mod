package com.hookahmod.block;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraftforge.event.world.BlockEvent;

import java.util.List;
import java.util.Random;

public final class HookahUpperBlock extends ShapedBlock {
    private static final HookahShape.CellShape EMPTY = new HookahShape.CellShape(List.of(), 1, List.of());
    public HookahUpperBlock() { super(MapColor.IRON, 2.5F); }

    @Override public EnumBlockRenderType getRenderType(IBlockState state) { return EnumBlockRenderType.INVISIBLE; }
    @Override public int quantityDropped(Random random) { return 0; }

    @Override HookahShape.CellShape shape(IBlockState state, IBlockAccess level, BlockPos pos) {
        IBlockState base = level.getBlockState(pos.down());
        return base.getBlock() == ModBlocks.HOOKAH.get() ? HookahBlock.geometry(base).upper() : EMPTY;
    }

    @Override public void neighborChanged(IBlockState state, World level, BlockPos pos, Block changed, BlockPos from) {
        if (!level.isRemote && level.getBlockState(pos.down()).getBlock() != ModBlocks.HOOKAH.get()) level.setBlockToAir(pos);
    }

    @Override public boolean onBlockActivated(World level, BlockPos pos, IBlockState state, EntityPlayer player,
                                              EnumHand hand, EnumFacing face, float x, float y, float z) {
        BlockPos below = pos.down();
        var base = level.getBlockState(below);
        return base.getBlock() == ModBlocks.HOOKAH.get() && level.isBlockModifiable(player, below)
                && base.getBlock().onBlockActivated(level, below, base, player, hand, face, x, y + 1, z);
    }

    @Override public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World level, BlockPos pos, EntityPlayer player) {
        var base = level.getBlockState(pos.down());
        return base.getBlock() == ModBlocks.HOOKAH.get()
                ? base.getBlock().getPickBlock(base, target, level, pos.down(), player) : ItemStack.EMPTY;
    }

    public static void checkBaseBreak(BlockEvent.BreakEvent event) {
        if (!event.getState().getBlock().equals(ModBlocks.HOOKAH_UPPER.get()) || !(event.getPlayer() instanceof EntityPlayerMP player)) return;
        BlockPos base = event.getPos().down();
        if (!player.world.getBlockState(base).getBlock().equals(ModBlocks.HOOKAH.get())) return;
        boolean allowed = com.hookahmod.PlatformHooks.allowBaseBreak(player, base);
        if (!allowed) event.setCanceled(true);
        HookahMod.LOGGER.debug("Checked upper hookah break player={} base={} allowed={}", player.getUniqueID(), base, allowed);
    }

    @Override public boolean removedByPlayer(IBlockState state, World level, BlockPos pos, EntityPlayer player, boolean harvest) {
        var base = level.getBlockState(pos.down());
        if (level.isRemote || base.getBlock() != ModBlocks.HOOKAH.get()) {
            return super.removedByPlayer(state, level, pos, player, harvest);
        }
        boolean removed = base.getBlock().removedByPlayer(base, level, pos.down(), player, harvest);
        HookahMod.LOGGER.debug("Breaking hookah from upper player={} pos={} harvest={} removed={}",
                player.getUniqueID(), pos, harvest, removed);
        return removed;
    }

    @Override public void harvestBlock(World level, EntityPlayer player, BlockPos pos, IBlockState state, TileEntity be, ItemStack tool) {
        BlockPos below = pos.down();
        var base = level.getBlockState(below);
        if (base.getBlock() == ModBlocks.HOOKAH.get()) {
            base.getBlock().harvestBlock(level, player, below, base, level.getTileEntity(below), tool);
        }
    }
}
