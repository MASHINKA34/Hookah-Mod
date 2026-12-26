package com.hookahmod.gametest;

import com.hookahmod.HookahMod;
import com.hookahmod.block.HookahBlock;
import com.hookahmod.block.HookahBlockEntity;
import com.hookahmod.registry.ModBlocks;
import com.hookahmod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("hookahmod_tests")
@PrefixGameTestTemplate(false)
public class HookahShapeGameTest {
    @GameTest(template = "empty")
    public static void upperLightingDoesNotReadTheBaseChunk(GameTestHelper helper) {
        var upper = ModBlocks.HOOKAH_UPPER.get().defaultBlockState();
        var isolated = (BlockGetter) java.lang.reflect.Proxy.newProxyInstance(
                BlockGetter.class.getClassLoader(), new Class<?>[]{BlockGetter.class}, (proxy, method, args) -> {
                    throw new AssertionError("Hookah lighting queried the world via " + method.getName());
                });
        int opacity = upper.getLightBlock(isolated, BlockPos.ZERO);
        HookahMod.LOGGER.debug("Tested hookah lighting without loading a chunk opacity={}", opacity);
        helper.assertTrue(opacity == 0 && upper.propagatesSkylightDown(isolated, BlockPos.ZERO),
                "The upper bowl must transmit skylight");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void bowlTrayCharcoalAndSocketFollowTheirVisibleParts(GameTestHelper helper) {
        BlockPos base = helper.absolutePos(new BlockPos(1,1,1));
        ServerLevel level = helper.getLevel();
        var state = ModBlocks.HOOKAH.get().defaultBlockState();
        level.setBlockAndUpdate(base, state);
        helper.assertTrue(level.getBlockState(base.above()).is(ModBlocks.HOOKAH_UPPER.get()), "Upper selection cell missing");
        Vec3 origin = Vec3.atLowerCornerOf(base);
        var chamfer = level.clip(new ClipContext(origin.add(0, 3./16, 4.5/16), origin.add(1, 3./16, 4.5/16),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, CollisionContext.empty()));
        helper.assertTrue(chamfer.getType() == HitResult.Type.BLOCK && Math.abs(chamfer.getLocation().x - origin.x - 4.83/16) < 1.e-6,
                "The glass must be picked on its exact diagonal face");
        for (int height : new int[]{21,23}) {
            var hit = level.clip(new ClipContext(origin.add(.5,height/16.,.02), origin.add(.5,height/16.,.9),
                    ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, CollisionContext.empty()));
            helper.assertTrue(hit.getType()==HitResult.Type.BLOCK && hit.getBlockPos().equals(base.above()), "Horizontal pick missed at model Y="+height);
        }
        var overBowl = new ClipContext(origin.add(.5,1.64,.01),origin.add(.5,1.64,.95),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, CollisionContext.empty());
        helper.assertTrue(level.clip(overBowl).getType()==HitResult.Type.MISS, "Empty bowl had a charcoal hitbox");
        var entity = (HookahBlockEntity) level.getBlockEntity(base);
        entity.getInventory().setItem(HookahBlockEntity.SLOT_COAL,new ItemStack(ModItems.HOOKAH_CHARCOAL.get()));
        helper.assertTrue(level.clip(overBowl).getBlockPos().equals(base.above()) && level.clip(overBowl).getType()==HitResult.Type.BLOCK,
                "Inserted charcoal did not gain a hitbox");
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            level.setBlockAndUpdate(base,level.getBlockState(base).setValue(HookahBlock.FACING,facing));
            var shape = level.getBlockState(base).getCollisionShape(level,base);
            Vec3 offset = Vec3.atLowerCornerOf(facing.getCounterClockWise().getNormal()).scale(3.4/16);
            Vec3 core = new Vec3(.5,15.5/16,.5);
            helper.assertTrue(shape.toAabbs().stream().anyMatch(box->box.contains(core.add(offset))), "Missing socket for "+facing);
            helper.assertTrue(shape.toAabbs().stream().noneMatch(box->box.contains(core.subtract(offset))), "Phantom socket for "+facing);
            helper.assertTrue(shape.toAabbs().stream().noneMatch(box->box.contains(3.95/16,3./16,3.95/16)), "Glass chamfer became square");
        }
        level.removeBlock(base,false);
        helper.assertTrue(level.isEmptyBlock(base.above()), "Removing the base left an upper hitbox");
        level.setBlockAndUpdate(base.above(),Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(base,state);
        helper.assertTrue(level.getBlockState(base.above()).is(Blocks.STONE),"Legacy migration overwrote an occupied upper cell");
        HookahMod.LOGGER.info("Verified hookah outline and collision base={} facings=4 coalStates=2",base);
        helper.succeed();
    }
}
