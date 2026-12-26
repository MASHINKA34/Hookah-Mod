package com.hookahmod.block;

import com.hookahmod.HookahMod;
import com.hookahmod.item.HookahHoseType;
import com.hookahmod.item.HookahTier;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

abstract class HookahEntityBase extends TileEntity implements ITickable {
    private HookahTier material = HookahTier.NORMAL;
    private boolean checkUpper;

    public abstract void repairUpper();
    public abstract void serverTick(World world, BlockPos pos, IBlockState state);
    public abstract void clientTick(World world, BlockPos pos, IBlockState state);

    public HookahTier material() { return material; }

    public void install(HookahTier tier) {
        material = tier;
        markDirty();
        HookahMod.LOGGER.debug("Stored hookah tier={} pos={}", tier, pos);
    }

    public IBlockState getBlockState() {
        var state = world.getBlockState(pos);
        return state.getPropertyKeys().contains(HookahBlock.TIER) ? state.withProperty(HookahBlock.TIER, material) : state;
    }

    @Override public boolean shouldRefresh(World level, BlockPos position, IBlockState before, IBlockState after) {
        return before.getBlock() != after.getBlock();
    }

    @Override public void onLoad() {
        super.onLoad();
        checkUpper = !world.isRemote;
        HookahMod.LOGGER.debug("Attached legacy hookah pos={} client={} tier={}", pos, world.isRemote, material);
    }

    @Override public void update() {
        if (world == null || isInvalid()) return;
        if (world.isRemote) clientTick(world, pos, getBlockState());
        else {
            if (checkUpper) {
                checkUpper = false;
                repairUpper();
            }
            serverTick(world, pos, getBlockState());
        }
    }

    @Override public double getMaxRenderDistanceSquared() {
        double distance = Math.max(32, Math.sqrt(HookahHoseType.maxRangeSqr()) + 16);
        return distance * distance;
    }

    @Override public AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(pos).grow(Math.sqrt(HookahHoseType.maxRangeSqr()) + 1);
    }

    public void load(NBTTagCompound tag) {
        super.readFromNBT(tag);
        String key = tag.getString("HookahTier");
        material = HookahTier.NORMAL;
        for (var candidate : HookahTier.values()) {
            if (candidate.getName().equals(key)) material = candidate;
        }
        HookahMod.LOGGER.debug("Read legacy hookah pos={} tier={} saved={}", pos, material, key);
    }

    protected void saveAdditional(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setString("HookahTier", material.getName());
        HookahMod.LOGGER.debug("Wrote legacy hookah pos={} tier={}", pos, material);
    }

    @Override public void readFromNBT(NBTTagCompound tag) { load(tag); }

    @Override public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        saveAdditional(tag);
        return tag;
    }

    @Override public NBTTagCompound getUpdateTag() { return writeToNBT(new NBTTagCompound()); }

    @Override public void handleUpdateTag(NBTTagCompound tag) {
        var old = material;
        load(tag);
        if (world != null && old != material) world.markBlockRangeForRenderUpdate(pos, pos);
    }

    @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
    @Override public void onDataPacket(NetworkManager network, SPacketUpdateTileEntity packet) {
        var tag = packet.getNbtCompound();
        if (tag != null) handleUpdateTag(tag);
        else HookahMod.LOGGER.warn("Received empty hookah update pos={}", pos);
    }
}
