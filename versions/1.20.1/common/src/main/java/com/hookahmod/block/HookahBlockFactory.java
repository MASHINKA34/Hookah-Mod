package com.hookahmod.block;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

interface HookahBlockFactory extends EntityBlock {
    @Override
    @Nullable
    default <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return createTickerHelper(type, ModBlockEntities.HOOKAH.get(),
                    (lvl, pos, st, be) -> be.clientTick(lvl, pos, st));
        }
        return createTickerHelper(type, ModBlockEntities.HOOKAH.get(),
                (lvl, pos, st, be) -> be.serverTick(lvl, pos, st));
    }

    @Nullable
    @Override
    default BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        HookahMod.LOGGER.debug("Creating hookah block entity pos={} state={}", pos, state);
        return new HookahBlockEntity(pos, state);
    }

    @SuppressWarnings("unchecked")
    @Nullable
    private static <A extends BlockEntity, E extends BlockEntity> BlockEntityTicker<A> createTickerHelper(
            BlockEntityType<A> actualType, BlockEntityType<E> expectedType, BlockEntityTicker<? super E> ticker) {
        return expectedType == actualType ? (BlockEntityTicker<A>) ticker : null;
    }
}
