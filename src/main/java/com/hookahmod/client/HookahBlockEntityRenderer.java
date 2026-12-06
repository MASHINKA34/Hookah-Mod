package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.smoking.MouthpiecePosition;
import com.hookahmod.block.CharcoalBriquette;
import com.hookahmod.block.HookahBlock;
import com.hookahmod.block.HookahBlockEntity;
import com.hookahmod.item.HookahHoseType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.mojang.math.Axis;

import java.util.UUID;

public class HookahBlockEntityRenderer implements BlockEntityRenderer<HookahBlockEntity> {

    private final HoseMotion hoseMotion = new HoseMotion();
    private static final ResourceLocation COAL_TEX = HookahMod.id("textures/entity/hookah_charcoal_cube.png");
    private static final ResourceLocation WATER_TEX = HookahMod.id("textures/entity/water_fill.png");

    public HookahBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(HookahBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        BlockState state = be.getBlockState();
        Direction facing = state.hasProperty(HookahBlock.FACING) ? state.getValue(HookahBlock.FACING) : Direction.NORTH;
        Level level = be.getLevel();

        // The preview OBJ already contains its decorative hose, water and
        // coals. Avoid drawing the legacy dynamic overlays on top of it.
        if (!(state.getBlock() instanceof HookahBlock hookah) || !hookah.hasDynamicParts()) return;

        HookahHoseType type = be.getHoseType();
        if (type.isPresent()) {
            Vec3 port = rotateLocal(HoseCurve.PORT, facing);
            Vec3 outward = Vec3.atLowerCornerOf(facing.getCounterClockWise().getNormal());
            UUID active = be.getActivePlayerUuid();
            HoseCurve curve;
            HoseGround ground = null;
            if (level != null && active != null && level.getPlayerByUUID(active) instanceof AbstractClientPlayer player) {
                MouthpieceAttachment.Inlet inlet = MouthpieceAttachment.locate(player, partialTick);
                Vec3 end = inlet.point().subtract(Vec3.atLowerCornerOf(be.getBlockPos()));
                Vec3 lag = hoseMotion.offset(be, active, level.getGameTime(), partialTick, MouthpiecePosition.hand(player, 1));
                curve = HoseCurve.held(port, outward, end, HoseCurve.DOWN, lag, type.getMaxLength(), 1, inlet.outward());
                ground = new HoseGround(level, be.getBlockPos());
            } else {
                hoseMotion.release(be);
                curve = HoseCurve.hanging(port, outward);
            }
            HoseRenderer.draw(pose, buffer.getBuffer(RenderType.entitySolid(HoseRenderer.texture(type))), curve, packedLight, ground);
        } else {
            hoseMotion.release(be);
        }

        // Water in glass body
        ItemStack water = be.getInventory().getItem(HookahBlockEntity.SLOT_WATER);
        if (!water.isEmpty()) {
            renderWater(pose, buffer, packedLight, packedOverlay, level, partialTick);
        }

        // Tobacco (flat sprite on bowl)
        ItemStack tobacco = be.getInventory().getItem(HookahBlockEntity.SLOT_TOBACCO);
        if (!tobacco.isEmpty()) {
            renderTobaccoFlat(pose, buffer, packedLight, packedOverlay, tobacco);
        }

        // 3D charcoal cube on top with pulsing emissive
        ItemStack coal = be.getInventory().getItem(HookahBlockEntity.SLOT_COAL);
        if (!coal.isEmpty()) {
            renderCoals(pose, buffer, packedOverlay, facing, level == null ? 0 : level.getGameTime() + partialTick);
        }
    }

    private void renderWater(PoseStack pose, MultiBufferSource buffer, int packedLight, int packedOverlay,
                             Level level, float partialTick) {
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(WATER_TEX));
        // subtle bob: animate water surface y over time
        float t = level == null ? 0 : (level.getGameTime() + partialTick);
        float wave = (float) (Math.sin(t * 0.08) * 0.005);
        float yMax = 0.32F + wave;
        // Cuboid inside glass body
        pose.pushPose();
        drawTintedCube(pose, vc,
                0.34F, 0.08F, 0.34F,
                0.66F, yMax,   0.66F,
                packedLight, packedOverlay,
                60, 140, 210, 180);
        pose.popPose();
    }

    private void renderTobaccoFlat(PoseStack pose, MultiBufferSource buffer, int packedLight, int packedOverlay, ItemStack tobacco) {
        String path = BuiltInRegistries.ITEM.getKey(tobacco.getItem()).getPath();
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutout(HookahMod.id("textures/item/" + path + ".png")));
        pose.pushPose();
        PoseStack.Pose mat = pose.last();
        // The filling fits inside the perforated lip, immediately underneath the coals.
        float y = 25.025F / 16F;
        float a = 6.75F / 16F, b = 9.25F / 16F;
        addVertex(mat, vc, a, y, a, 0, 0, 0, 1, 0, packedLight, packedOverlay, 255, 255, 255, 255);
        addVertex(mat, vc, a, y, b, 0, 1, 0, 1, 0, packedLight, packedOverlay, 255, 255, 255, 255);
        addVertex(mat, vc, b, y, b, 1, 1, 0, 1, 0, packedLight, packedOverlay, 255, 255, 255, 255);
        addVertex(mat, vc, b, y, a, 1, 0, 0, 1, 0, packedLight, packedOverlay, 255, 255, 255, 255);
        pose.popPose();
    }

    static void renderCoals(PoseStack pose, MultiBufferSource buffer, int packedOverlay, Direction facing, float time) {
        double pulse = 0.5 + 0.5 * Math.sin(time * 0.12);
        int blockLight = 11 + (int) (pulse * 4);
        int packedLight = LightTexture.pack(blockLight, 15);

        int rTint = 255;
        int gTint = (int) (160 + (1.0 - pulse) * 80);
        int bTint = (int) (80  + (1.0 - pulse) * 120);

        VertexConsumer vc = buffer.getBuffer(RenderType.entitySolid(COAL_TEX));

        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot()));
        for (CharcoalBriquette piece : CharcoalBriquette.STACK) {
            pose.pushPose();
            pose.translate(0, piece.baseY(), 0);
            pose.mulPose(piece.rotation());
            drawTintedCube(pose, vc, -piece.halfWidth(), 0, -piece.halfDepth(),
                    piece.halfWidth(), piece.height(), piece.halfDepth(), packedLight, packedOverlay, rTint, gTint, bTint, 255);
            pose.popPose();
        }
        pose.popPose();
    }

    private static Vec3 rotateLocal(Vec3 v, Direction facing) {
        double cx = v.x - 0.5, cz = v.z - 0.5;
        return switch (facing) {
            case EAST -> new Vec3(0.5 - cz, v.y, 0.5 + cx);
            case SOUTH -> new Vec3(0.5 - cx, v.y, 0.5 - cz);
            case WEST -> new Vec3(0.5 + cz, v.y, 0.5 - cx);
            default -> v;
        };
    }

    private static void drawTintedCube(PoseStack pose, VertexConsumer vc,
                                       float minX, float minY, float minZ,
                                       float maxX, float maxY, float maxZ,
                                       int light, int overlay,
                                       int r, int g, int b, int a) {
        PoseStack.Pose m = pose.last();
        // Top (+Y)
        addVertex(m, vc, minX, maxY, minZ, 0, 0,  0,  1, 0, light, overlay, r, g, b, a);
        addVertex(m, vc, minX, maxY, maxZ, 0, 1,  0,  1, 0, light, overlay, r, g, b, a);
        addVertex(m, vc, maxX, maxY, maxZ, 1, 1,  0,  1, 0, light, overlay, r, g, b, a);
        addVertex(m, vc, maxX, maxY, minZ, 1, 0,  0,  1, 0, light, overlay, r, g, b, a);
        // Bottom (-Y)
        addVertex(m, vc, minX, minY, minZ, 0, 0,  0, -1, 0, light, overlay, r, g, b, a);
        addVertex(m, vc, maxX, minY, minZ, 1, 0,  0, -1, 0, light, overlay, r, g, b, a);
        addVertex(m, vc, maxX, minY, maxZ, 1, 1,  0, -1, 0, light, overlay, r, g, b, a);
        addVertex(m, vc, minX, minY, maxZ, 0, 1,  0, -1, 0, light, overlay, r, g, b, a);
        // North (-Z)
        addVertex(m, vc, minX, minY, minZ, 0, 1,  0,  0, -1, light, overlay, r, g, b, a);
        addVertex(m, vc, minX, maxY, minZ, 0, 0,  0,  0, -1, light, overlay, r, g, b, a);
        addVertex(m, vc, maxX, maxY, minZ, 1, 0,  0,  0, -1, light, overlay, r, g, b, a);
        addVertex(m, vc, maxX, minY, minZ, 1, 1,  0,  0, -1, light, overlay, r, g, b, a);
        // South (+Z)
        addVertex(m, vc, minX, minY, maxZ, 0, 1,  0,  0, 1, light, overlay, r, g, b, a);
        addVertex(m, vc, maxX, minY, maxZ, 1, 1,  0,  0, 1, light, overlay, r, g, b, a);
        addVertex(m, vc, maxX, maxY, maxZ, 1, 0,  0,  0, 1, light, overlay, r, g, b, a);
        addVertex(m, vc, minX, maxY, maxZ, 0, 0,  0,  0, 1, light, overlay, r, g, b, a);
        // East (+X)
        addVertex(m, vc, maxX, minY, minZ, 0, 1,  1,  0, 0, light, overlay, r, g, b, a);
        addVertex(m, vc, maxX, maxY, minZ, 0, 0,  1,  0, 0, light, overlay, r, g, b, a);
        addVertex(m, vc, maxX, maxY, maxZ, 1, 0,  1,  0, 0, light, overlay, r, g, b, a);
        addVertex(m, vc, maxX, minY, maxZ, 1, 1,  1,  0, 0, light, overlay, r, g, b, a);
        // West (-X)
        addVertex(m, vc, minX, minY, minZ, 0, 1, -1,  0, 0, light, overlay, r, g, b, a);
        addVertex(m, vc, minX, minY, maxZ, 1, 1, -1,  0, 0, light, overlay, r, g, b, a);
        addVertex(m, vc, minX, maxY, maxZ, 1, 0, -1,  0, 0, light, overlay, r, g, b, a);
        addVertex(m, vc, minX, maxY, minZ, 0, 0, -1,  0, 0, light, overlay, r, g, b, a);
    }

    private static void addVertex(PoseStack.Pose mat, VertexConsumer vc,
                                  float x, float y, float z,
                                  float u, float v,
                                  float nx, float ny, float nz,
                                  int light, int overlay,
                                  int r, int g, int b, int a) {
        vc.addVertex(mat.pose(), x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(mat, nx, ny, nz);
    }



    // Coal cube, tobacco disc and the (possibly long, draped) hose render
    // outside the 1x1x1 block cell. Without a widened box the BER gets
    // frustum-culled the moment the block's own cell leaves view — e.g. the
    // coal vanishes when you tilt the camera up at close range.
    @Override
    public AABB getRenderBoundingBox(HookahBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(Math.max(2.0, be.getHoseType().getMaxLength() + 1.0));
    }

    @Override
    public boolean shouldRenderOffScreen(HookahBlockEntity be) { return false; }

    @Override
    public int getViewDistance() { return Math.max(32, (int) Math.sqrt(HookahHoseType.maxRangeSqr()) + 16); }
}
