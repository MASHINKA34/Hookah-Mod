package com.hookahmod.block;

import com.hookahmod.HookahMod;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

abstract class HookahEntityBase extends TileEntity implements ITickableTileEntity {
    private boolean checkUpper;

    HookahEntityBase(TileEntityType<?> type, BlockPos pos, BlockState state) {
        // Forge sets the position and block state when attaching the tile to the chunk.
        super(type);
    }

    public abstract void repairUpper();

    @Override public double getViewDistance() {
        return Math.max(32, (int) Math.sqrt(com.hookahmod.item.HookahHoseType.maxRangeSqr()) + 16);
    }
    public abstract void clientTick(World level, BlockPos pos, BlockState state);
    public abstract void serverTick(World level, BlockPos pos, BlockState state);

    @Override public void tick() {
        if (level == null || isRemoved()) return;
        if (level.isClientSide) clientTick(level, worldPosition, getBlockState());
        else {
            if (checkUpper) {
                checkUpper = false;
                HookahMod.LOGGER.debug("Checking upper hookah after chunk load pos={}", worldPosition);
                repairUpper();
            }
            serverTick(level, worldPosition, getBlockState());
        }
    }

    @Override public void onLoad() {
        super.onLoad();
        HookahMod.LOGGER.debug("Attached hookah tile pos={} client={}", worldPosition, level.isClientSide);
        // On Forge 34 and 35 the chunk is still being attached here. Reading
        // its block states before the first tick waits for this same load.
        checkUpper = !level.isClientSide;
    }

    @Override public CompoundNBT save(CompoundNBT tag) {
        saveAdditional(tag);
        return tag;
    }

    protected void saveAdditional(CompoundNBT tag) {
        super.save(tag);
    }

    @Override public void handleUpdateTag(BlockState state, CompoundNBT tag) {
        HookahMod.LOGGER.debug("Updating hookah tile pos={} active={}", worldPosition, tag.hasUUID("ActivePlayer"));
        load(state, tag);
    }

    @Override public void onDataPacket(NetworkManager network, SUpdateTileEntityPacket packet) {
        CompoundNBT tag = packet.getTag();
        if (tag != null) handleUpdateTag(getBlockState(), tag);
        else HookahMod.LOGGER.warn("Received empty hookah tile update pos={}", worldPosition);
    }
}
