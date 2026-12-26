package com.hookahmod.block;

import com.hookahmod.HookahMod;
import net.fabricmc.fabric.api.block.entity.BlockEntityClientSerializable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.TickableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

abstract class HookahEntityBase extends BlockEntity implements TickableBlockEntity, BlockEntityClientSerializable {
    HookahEntityBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type);
    }

    public abstract void repairUpper();
    public abstract void clientTick(Level level, BlockPos pos, BlockState state);
    public abstract void serverTick(Level level, BlockPos pos, BlockState state);

    @Override public double getViewDistance() {
        return Math.max(32, (int) Math.sqrt(com.hookahmod.item.HookahHoseType.maxRangeSqr()) + 16);
    }

    @Override public void tick() {
        if (level == null || isRemoved()) return;
        if (level.isClientSide) clientTick(level, worldPosition, getBlockState());
        else serverTick(level, worldPosition, getBlockState());
    }

    @Override public CompoundTag save(CompoundTag tag) {
        saveAdditional(tag);
        return tag;
    }

    protected void saveAdditional(CompoundTag tag) {
        super.save(tag);
    }

    @Override public void fromClientTag(CompoundTag tag) {
        // Vanilla load reads the position from NBT. The Fabric update packet carries
        // it in the header, separate from the tag.
        tag.putInt("x", worldPosition.getX());
        tag.putInt("y", worldPosition.getY());
        tag.putInt("z", worldPosition.getZ());
        HookahMod.LOGGER.debug("Applying Fabric hookah update pos={} active={}", worldPosition, tag.hasUUID("ActivePlayer"));
        load(getBlockState(), tag);
    }
}
