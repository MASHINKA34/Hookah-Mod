package com.hookahmod.client.particle;

import com.hookahmod.HookahMod;
import com.hookahmod.block.HookahBlock;
import com.hookahmod.block.WhiteMonsterBlock;
import com.hookahmod.registry.ModBlocks;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;

import java.util.function.Consumer;

/** Keep the particle count independent of the number of boxes in the selection shape. */
public final class HookahBreakParticles implements IClientBlockExtensions {
    private static final int PER_CAN = 6;
    private static final int PER_HOOKAH = 12;

    @Override
    public boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine manager) {
        try {
            var fragment = new BlockParticleOption(ParticleTypes.BLOCK, state).setPos(pos);
            var random = level.getRandom();
            return scatter(state, pos, random, point -> level.addParticle(fragment,
                    pos.getX() + point.x, pos.getY() + point.y, pos.getZ() + point.z,
                    (point.x - .5) * .3, .06 + random.nextDouble() * .1, (point.z - .5) * .3));
        } catch (RuntimeException error) {
            HookahMod.LOGGER.error("Could not emit block break particles state={} pos={}", state, pos, error);
            throw error;
        }
    }

    static boolean scatter(BlockState state, BlockPos pos, RandomSource random, Consumer<Vec3> emit) {
        long start = System.nanoTime();
        // The base already includes the tray and bowl. Never emit a second burst for the upper cell.
        if (!state.shouldSpawnTerrainParticles() || state.is(ModBlocks.HOOKAH_UPPER.get())) {
            HookahMod.LOGGER.debug("Skipped disabled or duplicate break particles state={} pos={}", state, pos);
            return true;
        }
        boolean cans = state.getBlock() instanceof WhiteMonsterBlock;
        if (!cans && !state.is(ModBlocks.HOOKAH.get())) {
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
            var edge = edges.get(random.nextInt(first, end));
            emit.accept(edge.a().lerp(edge.b(), random.nextDouble()));
        }
        HookahMod.LOGGER.debug("Handled block break particles state={} pos={} requested={} durationMs={}",
                state, pos, count, (System.nanoTime() - start) / 1_000_000.0);
        return true;
    }
}
