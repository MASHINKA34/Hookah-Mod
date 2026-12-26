package com.hookahmod.combat;

import com.hookahmod.HookahMod;
import com.hookahmod.integration.KingdomsIntegration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.level.BlockEvent;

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
        if (!canChange(level, player, pos) || level.captureBlockSnapshots || level.restoringBlockSnapshots) return false;
        BlockState state = level.getBlockState(pos);
        if (MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player))) return false;
        return level.getBlockState(pos) == state && level.removeBlock(pos, false);
    }

    public static boolean place(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, Direction face) {
        if (!canChange(level, player, pos) || level.captureBlockSnapshots || level.restoringBlockSnapshots) return false;
        BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        int snapshotCount = level.capturedBlockSnapshots.size();
        boolean changed;
        level.captureBlockSnapshots = true;
        try {
            changed = level.setBlock(pos, state, Block.UPDATE_ALL);
        } finally {
            level.captureBlockSnapshots = false;
            level.capturedBlockSnapshots.subList(snapshotCount, level.capturedBlockSnapshots.size()).clear();
        }
        if (!changed) return false;

        boolean allowed = false;
        try {
            allowed = !ForgeEventFactory.onBlockPlace(player, snapshot, face);
        } finally {
            if (!allowed) {
                level.restoringBlockSnapshots = true;
                try {
                    // Forge defaults to refusing a restore when the state has changed.
                    // Roll back our pending placement the same way as ForgeHooks.
                    boolean restored = snapshot.restore(true, false);
                    HookahMod.LOGGER.debug("Rolled back smoke placement player={} pos={} block={} restored={}",
                            player.getUUID(), pos, state, restored);
                    if (!restored) throw new IllegalStateException("Smoke placement rollback failed at " + pos);
                } finally {
                    level.restoringBlockSnapshots = false;
                }
            }
        }
        if (!allowed) return false;

        BlockState placed = level.getBlockState(pos);
        HookahMod.LOGGER.debug("Accepted smoke placement player={} pos={} block={}", player.getUUID(), pos, placed);
        placed.onPlace(level, pos, snapshot.getReplacedBlock(), false);
        level.markAndNotifyBlock(pos, level.getChunkAt(pos), snapshot.getReplacedBlock(), placed, Block.UPDATE_ALL, 512);
        return true;
    }
}
