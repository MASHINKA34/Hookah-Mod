package com.hookahmod.client;

import com.hookahmod.block.HookahBlock;
import com.hookahmod.block.HookahShape;
import com.hookahmod.block.WhiteMonsterBlock;
import com.hookahmod.registry.ModBlocks;
import com.hookahmod.client.legacy.PoseStack;
import com.hookahmod.client.legacy.VertexConsumer;
import net.minecraft.client.Minecraft;
import com.hookahmod.client.legacy.RenderType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.state.IBlockState;

import net.minecraftforge.client.event.DrawBlockHighlightEvent;

final class HookahOutline {
    private HookahOutline() {}

    static void render(DrawBlockHighlightEvent event) {
        var level = Minecraft.getMinecraft().world;
        if (level == null) return;
        var target = event.getTarget();
        if (target == null
                || target.typeOfHit != net.minecraft.util.math.RayTraceResult.Type.BLOCK) return;
        BlockPos pos = target.getBlockPos();
        IBlockState state = level.getBlockState(pos);
        HookahShape shape;
        if (state.getBlock() instanceof WhiteMonsterBlock) {
            shape = WhiteMonsterBlock.geometry(state);
        } else {
            if (state.getBlock().equals(ModBlocks.HOOKAH_UPPER.get())) {
                pos = pos.down();
                state = level.getBlockState(pos);
            }
            if (!state.getBlock().equals(ModBlocks.HOOKAH.get())) return;
            shape = HookahBlock.geometry(state);
        }
        if (!level.getWorldBorder().contains(pos)) return;
        event.setCanceled(true);
        net.minecraft.util.math.Vec3d eye = LegacyView.current().getPosition().subtract(new net.minecraft.util.math.Vec3d(pos));
        // Lift the outline just towards the eye to avoid depth fighting on a bevel.
        net.minecraft.util.math.Vec3d offset = eye.subtract(.5, .8, .5).normalize().scale(.0008).subtract(eye);
        PoseStack stack = new PoseStack();
        stack.pushPose();
        stack.translate(offset.x, offset.y, offset.z);
        try (var buffer = new com.hookahmod.client.legacy.MultiBufferSource()) {
            VertexConsumer lines = buffer.getBuffer(RenderType.lines());
            for (HookahShape.Edge edge : shape.edges()) {
                if (!edge.silhouettes(eye)) continue;
                vertex(lines, stack.last(), edge.a(), edge.direction());
                vertex(lines, stack.last(), edge.b(), edge.direction());
            }
        }
        stack.popPose();
    }

    private static void vertex(VertexConsumer lines, PoseStack.Pose transform, net.minecraft.util.math.Vec3d point, net.minecraft.util.math.Vec3d direction) {
        lines.vertex(transform.pose(), (float) point.x, (float) point.y, (float) point.z)
                .color(0, 0, 0, 102)
                .normal(transform.normal(), (float) direction.x, (float) direction.y, (float) direction.z).endVertex();
    }
}
