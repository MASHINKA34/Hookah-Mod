package com.hookahmod.client.particle;

import com.hookahmod.HookahMod;
import com.hookahmod.block.HookahBlock;
import com.hookahmod.block.WhiteMonsterBlock;
import com.hookahmod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(EphemeralTestServerProvider.class)
class HookahBreakParticlesTest {
    @Test
    void breakEffectsStayBoundedForDetailedShapes(MinecraftServer server) {
        HookahMod.LOGGER.debug("Checking break particles with registries from {}", server.getClass().getSimpleName());
        for (var can : List.of(ModBlocks.WHITE_MONSTER, ModBlocks.EMPTY_WHITE_MONSTER)) {
            for (int count = 1; count <= 3; count++) {
                var state = can.get().defaultBlockState().setValue(WhiteMonsterBlock.COUNT, count);
                var points = checkBurst(state, count * 6);
                if (count == 2) assertEquals(6, points.stream().filter(p -> p.x < .5).count());
                if (count == 3) {
                    for (var center : List.of(new Vec3(4.25, 0, 10.75), new Vec3(11.75, 0, 10.75), new Vec3(8, 0, 4.25))) {
                        assertEquals(6, points.stream().filter(p -> Math.hypot(p.x * 16 - center.x, p.z * 16 - center.z) < 3.3).count());
                    }
                }
            }
        }
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            for (boolean coal : List.of(false, true)) {
                var state = ModBlocks.HOOKAH.get().defaultBlockState()
                        .setValue(HookahBlock.FACING, facing).setValue(HookahBlock.HAS_COAL, coal);
                var points = checkBurst(state, 12);
                assertTrue(points.stream().anyMatch(p -> p.y > 1));
                assertTrue(points.stream().anyMatch(p -> p.y < 1));
            }
        }
        checkBurst(ModBlocks.HOOKAH_UPPER.get().defaultBlockState(), 0);
        assertFalse(HookahBreakParticles.scatter(Blocks.STONE.defaultBlockState(), BlockPos.ZERO,
                RandomSource.create(42), p -> fail("Vanilla blocks must keep their default effects")));
    }

    private static List<Vec3> checkBurst(BlockState state, int expected) {
        var points = new ArrayList<Vec3>();
        assertTrue(HookahBreakParticles.scatter(state, BlockPos.ZERO, RandomSource.create(42), points::add),
                "Must suppress the default per-box particle burst");
        assertEquals(expected, points.size());
        int boxes = state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs().size();
        HookahMod.LOGGER.info("Verified break particles state={} boxes={} vanillaMinimum={} requested={}",
                state, boxes, 8 * boxes, points.size());
        return points;
    }
}
