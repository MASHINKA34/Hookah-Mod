package com.hookahmod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

// Fabric uses vanilla update tags. The load callback is registered in ServerEvents.
abstract class HookahEntityBase extends BlockEntity {
    HookahEntityBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract void repairUpper();
}
