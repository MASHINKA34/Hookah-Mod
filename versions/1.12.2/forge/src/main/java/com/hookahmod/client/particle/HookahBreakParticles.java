package com.hookahmod.client.particle;

import com.hookahmod.HookahMod;
import com.hookahmod.block.HookahBlock;
import com.hookahmod.block.WhiteMonsterBlock;
import com.hookahmod.registry.ModBlocks;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.Block;
import net.minecraft.util.EnumParticleTypes;
import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.block.state.IBlockState;



import java.util.function.Consumer;

/** Keep the particle count independent of the number of boxes in the selection shape. */
public final class HookahBreakParticles {
    private static final int PER_CAN = 6;
    private static final int PER_HOOKAH = 12;

    public static boolean addDestroyEffects(IBlockState state, World level, BlockPos pos, ParticleManager manager) {
        try {
            int fragment = Block.getStateId(state);
            var random = level.rand;
            return scatter(state, pos, random, point -> level.spawnParticle(EnumParticleTypes.BLOCK_CRACK,
                    pos.getX() + point.x, pos.getY() + point.y, pos.getZ() + point.z,
                    (point.x - .5) * .3, .06 + random.nextDouble() * .1, (point.z - .5) * .3, fragment));
        } catch (RuntimeException error) {
            HookahMod.LOGGER.error("Could not emit block break particles state={} pos={}", state, pos, error);
            throw error;
        }
    }

    static boolean scatter(IBlockState state, BlockPos pos, Random random, Consumer<net.minecraft.util.math.Vec3d> emit) {
        long start = System.nanoTime();
        // The base already includes the tray and bowl. Never emit a second burst for the upper cell.
        if (state.getMaterial() == net.minecraft.block.material.Material.AIR || state.getBlock().equals(ModBlocks.HOOKAH_UPPER.get())) {
            HookahMod.LOGGER.debug("Skipped disabled or duplicate break particles state={} pos={}", state, pos);
            return true;
        }
        boolean cans = state.getBlock() instanceof WhiteMonsterBlock;
        if (!cans && !state.getBlock().equals(ModBlocks.HOOKAH.get())) {
            HookahMod.LOGGER.debug("Using default break particles state={} pos={}", state, pos);
            return false;
        }
        int count = cans ? state.getValue(WhiteMonsterBlock.COUNT) * PER_CAN : PER_HOOKAH;
        var edges = (cans ? WhiteMonsterBlock.geometry(state) : HookahBlock.geometry(state)).edges();
        count = Math.min(count, edges.size());
        // Edges are grouped by can. Sample each interval so even a triple gets six fragments per can.
        for (int i = 0; i < count; i++) {
            int first = i * edges.size() / count;
            int end = (i + 1) * edges.size() / count;
            var edge = edges.get(first + random.nextInt(end - first));
            emit.accept(com.hookahmod.client.LegacyGraphics.lerp(edge.a(), edge.b(), random.nextDouble()));
        }
        HookahMod.LOGGER.debug("Handled block break particles state={} pos={} requested={} durationMs={}",
                state, pos, count, (System.nanoTime() - start) / 1_000_000.0);
        return true;
    }
}
