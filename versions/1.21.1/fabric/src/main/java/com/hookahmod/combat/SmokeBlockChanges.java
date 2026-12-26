package com.hookahmod.combat;

import com.hookahmod.HookahMod;
import com.hookahmod.PlatformHooks;
import com.hookahmod.integration.KingdomsIntegration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class SmokeBlockChanges {
    private SmokeBlockChanges() {}

    public static boolean canChange(ServerLevel level, ServerPlayer player, BlockPos pos) {
        return !player.isSpectator() && player.getAbilities().mayBuild
                && !level.isOutsideBuildHeight(pos)
                && level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null
                && level.mayInteract(player, pos)
                && KingdomsIntegration.canMoveHookahBlock(player, pos);
    }

    public static boolean remove(ServerLevel level, ServerPlayer player, BlockPos pos) {
        if (!canChange(level, player, pos)) return false;
        BlockState state = level.getBlockState(pos);
        if (PlatformHooks.cancelPickup(level, pos, state, player)) return false;
        boolean removed = level.getBlockState(pos) == state && level.removeBlock(pos, false);
        HookahMod.LOGGER.debug("Smoke removed block player={} pos={} state={} removed={}", player.getUUID(), pos, state, removed);
        return removed;
    }

    public static boolean place(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, Direction face) {
        if (!canChange(level, player, pos)) return false;
        var before = level.getBlockState(pos);
        if (!before.isAir() && PlatformHooks.cancelPickup(level, pos, before, player)) return false;
        boolean placed = level.getBlockState(pos) == before && level.setBlock(pos, state, Block.UPDATE_ALL);
        HookahMod.LOGGER.debug("Smoke placed block player={} pos={} state={} placed={}", player.getUUID(), pos, state, placed);
        return placed;
    }
}
