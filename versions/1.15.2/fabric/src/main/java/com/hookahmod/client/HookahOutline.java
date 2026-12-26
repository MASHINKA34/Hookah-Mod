package com.hookahmod.client;

import com.hookahmod.block.HookahBlock;
import com.hookahmod.block.HookahShape;
import com.hookahmod.block.WhiteMonsterBlock;
import com.hookahmod.registry.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class HookahOutline {
    private HookahOutline() {}

    public static boolean render(PoseStack stack, VertexConsumer lines, BlockPos pos, Vec3 camera) {
        var level = Minecraft.getInstance().level;
        if (level == null) return true;
        BlockState state = level.getBlockState(pos);
        HookahShape shape;
        if (state.getBlock() instanceof WhiteMonsterBlock) {
            shape = WhiteMonsterBlock.geometry(state);
        } else {
            if (state.getBlock().equals(ModBlocks.HOOKAH_UPPER.get())) {
                pos = pos.below();
                state = level.getBlockState(pos);
            }
            if (!state.getBlock().equals(ModBlocks.HOOKAH.get())) return true;
            shape = HookahBlock.geometry(state);
        }
        if (!level.getWorldBorder().isWithinBounds(pos)) return true;
        Vec3 eye = camera.subtract(new Vec3(pos));
        // Lift the outline just towards the eye to avoid depth fighting on a bevel.
        Vec3 offset = eye.subtract(.5, .8, .5).normalize().scale(.0008).subtract(eye);
        stack.pushPose();
        stack.translate(offset.x, offset.y, offset.z);
        for (HookahShape.Edge edge : shape.edges()) {
            if (!edge.silhouettes(eye)) continue;
            vertex(lines, stack.last(), edge.a(), edge.direction());
            vertex(lines, stack.last(), edge.b(), edge.direction());
        }
        stack.popPose();
        return false;
    }

    private static void vertex(VertexConsumer lines, PoseStack.Pose transform, Vec3 point, Vec3 direction) {
        lines.vertex(transform.pose(), (float) point.x, (float) point.y, (float) point.z)
                .color(0, 0, 0, 102)
                .normal(transform.normal(), (float) direction.x, (float) direction.y, (float) direction.z).endVertex();
    }
}
