package com.hookahmod.client;

import com.hookahmod.block.HookahBlock;
import com.hookahmod.block.HookahShape;
import com.hookahmod.block.WhiteMonsterBlock;
import com.hookahmod.registry.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

final class HookahOutline {
    private HookahOutline() {}

    static void render(RenderHighlightEvent.Block event) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        BlockPos pos = event.getTarget().getBlockPos();
        BlockState state = level.getBlockState(pos);
        HookahShape shape;
        if (state.getBlock() instanceof WhiteMonsterBlock) {
            shape = WhiteMonsterBlock.geometry(state);
        } else {
            if (state.is(ModBlocks.HOOKAH_UPPER.get())) {
                pos = pos.below();
                state = level.getBlockState(pos);
            }
            if (!state.is(ModBlocks.HOOKAH.get())) return;
            shape = HookahBlock.geometry(state);
        }
        if (!level.getWorldBorder().isWithinBounds(pos)) return;
        event.setCanceled(true);
        Vec3 eye = event.getCamera().getPosition().subtract(Vec3.atLowerCornerOf(pos));
        // Lift the outline just towards the eye to avoid depth fighting on a bevel.
        Vec3 offset = eye.subtract(.5, .8, .5).normalize().scale(.0008).subtract(eye);
        PoseStack stack = event.getPoseStack();
        stack.pushPose();
        stack.translate(offset.x, offset.y, offset.z);
        VertexConsumer lines = event.getMultiBufferSource().getBuffer(RenderType.lines());
        for (HookahShape.Edge edge : shape.edges()) {
            if (!edge.silhouettes(eye)) continue;
            vertex(lines, stack.last(), edge.a(), edge.direction());
            vertex(lines, stack.last(), edge.b(), edge.direction());
        }
        stack.popPose();
    }

    private static void vertex(VertexConsumer lines, PoseStack.Pose transform, Vec3 point, Vec3 direction) {
        lines.addVertex(transform.pose(), (float) point.x, (float) point.y, (float) point.z)
                .setColor(0, 0, 0, 102)
                .setNormal(transform, (float) direction.x, (float) direction.y, (float) direction.z);
    }
}
