package com.hookahmod.gametest;

import com.hookahmod.client.HoseGround;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("hookahmod_tests")
@PrefixGameTestTemplate(false)
public class HoseGroundGameTest {
    @GameTest(template = "empty")
    public static void restingBraidFollowsBlocksSlabsAndOpenEdges(GameTestHelper helper) {
        BlockPos floor = new BlockPos(0, 1, 0);
        BlockPos origin = helper.absolutePos(floor.above());
        helper.setBlock(floor, Blocks.STONE);
        helper.setBlock(floor.east(), Blocks.AIR);
        HoseGround solid = new HoseGround(helper.getLevel(), origin);
        helper.assertTrue(Math.abs(solid.support(new Vec3(0.5, -0.18, 0.5)).y - 0.060) < 1.0E-6,
                "Braid must rest on top of the full block");
        Vec3 overAir = new Vec3(1.5, -0.18, 0.5);
        helper.assertTrue(solid.support(overAir).equals(overAir), "Braid must hang freely past the edge");
        helper.setBlock(floor, Blocks.STONE_SLAB);
        double onSlab = new HoseGround(helper.getLevel(), origin).support(new Vec3(0.5, -0.55, 0.5)).y;
        helper.assertTrue(Math.abs(onSlab - (-0.5 + 0.060)) < 1.0E-6,
                "Braid must rest at slab height");
        helper.succeed();
    }
}
