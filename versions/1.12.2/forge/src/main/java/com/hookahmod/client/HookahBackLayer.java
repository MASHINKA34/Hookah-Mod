package com.hookahmod.client;

import com.hookahmod.smoking.MouthpiecePosition;
import com.hookahmod.block.HookahBlock;
import com.hookahmod.item.HookahHoseType;
import com.hookahmod.item.HookahTier;
import com.hookahmod.item.WornHookah;
import com.hookahmod.registry.ModBlocks;
import com.hookahmod.client.legacy.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.entity.AbstractClientPlayer;
import com.hookahmod.client.legacy.MultiBufferSource;
import com.hookahmod.client.legacy.RenderType;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;

import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumFacing;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.UUID;

public class HookahBackLayer implements LayerRenderer<AbstractClientPlayer> {
    private final net.minecraft.client.renderer.entity.RenderPlayer renderer;

    private final HoseMotion hoseMotion = new HoseMotion();

    private static final float BACK_SCALE = 0.58F;
    private static final float BACK_X = -BACK_SCALE * 0.5F;
    private static final float BACK_Y = 0.82F;
    private static final float BACK_Z = 0.54F;

    @Override public boolean shouldCombineTextures() { return false; }

    public HookahBackLayer(net.minecraft.client.renderer.entity.RenderPlayer renderer) {
        this.renderer = renderer;
    }

    @Override
    public void doRenderLayer(AbstractClientPlayer player, float stride, float amount, float delta, float age, float yaw, float pitch, float scale) {
        try (var buffers = new MultiBufferSource()) {
            draw(new PoseStack(), buffers, player.getBrightnessForRender(), player, stride, amount, delta, age, yaw, pitch);
        }
    }

    private void draw(PoseStack pose, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack stack = player.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
        if (!WornHookah.isHookahStack(stack)) {
            hoseMotion.release(player);
            return;
        }

        boolean lit = WornHookah.hasCoal(stack);
        int light = lit ? litBlockLight(packedLight, 8) : packedLight;

        renderHookahBlockModel(pose, buffer, light, lit, HookahTier.fromStack(stack));

        if (lit) {
            pose.pushPose();
            applyBackHookahTransform(pose);
            HookahBlockEntityRenderer.renderCoals(pose, buffer, 0, EnumFacing.NORTH,
                    player.world.getTotalWorldTime() + partialTick);
            pose.popPose();
        }

        HookahHoseType hoseType = WornHookah.getHoseType(stack);
        if (hoseType.isPresent()) {
            renderHose(pose, buffer, light, player, stack, hoseType, partialTick);
        } else {
            hoseMotion.release(player);
        }
    }

    private void applyBackHookahTransform(PoseStack pose) {
        pose.applyBody(renderer.getMainModel().bipedBody);
        pose.translate(BACK_X, BACK_Y, BACK_Z);
        pose.mulPose(PoseStack.yDegrees(180.0F));
        pose.mulPose(PoseStack.zDegrees(180.0F));
        pose.scale(BACK_SCALE, BACK_SCALE, BACK_SCALE);
    }

    private void renderHookahBlockModel(PoseStack pose, MultiBufferSource buffer, int packedLight, boolean lit, HookahTier tier) {
        pose.pushPose();
        applyBackHookahTransform(pose);
        PoseStack.renderBlock(
                ModBlocks.HOOKAH.get().getDefaultState().withProperty(HookahBlock.HAS_COAL, lit).withProperty(HookahBlock.TIER, tier),
                pose,
                buffer,
                packedLight,
                0
        );
        pose.popPose();
    }

    private void renderHose(PoseStack pose, MultiBufferSource buffer, int packedLight, AbstractClientPlayer wearer,
                            ItemStack hookahStack, HookahHoseType type, float partialTick) {
        pose.pushPose();
        applyBackHookahTransform(pose);
        UUID holder = WornHookah.getActivePlayerUuid(hookahStack);
        HoseCurve curve;
        HoseGround ground = null;
        if (holder != null && wearer.world.getPlayerEntityByUUID(holder) instanceof AbstractClientPlayer player) {
            Matrix4f worldToLocal = LegacyTransforms.world(pose.last().pose()).invert();
            net.minecraft.util.math.Vec3d camera = LegacyView.current().getPosition();
            MouthpieceAttachment.Inlet inlet = MouthpieceAttachment.locate(player, partialTick);
            net.minecraft.util.math.Vec3d end = LegacyTransforms.point(worldToLocal.transformPosition(LegacyTransforms.vector(inlet.point().subtract(camera))));
            net.minecraft.util.math.Vec3d inletDirection = LegacyTransforms.point(worldToLocal.transformDirection(LegacyTransforms.vector(inlet.outward()))).normalize();
            // The spring is tracked in world space so turning the camera cannot set the hose swinging.
            net.minecraft.util.math.Vec3d target = LegacyGraphics.lerp(wearer.getPositionVector(), MouthpiecePosition.hand(player, 1), 0.60);
            net.minecraft.util.math.Vec3d drift = hoseMotion.offset(wearer, holder, wearer.world.getTotalWorldTime(), partialTick, target);
            net.minecraft.util.math.Vec3d lag = LegacyTransforms.point(worldToLocal.transformDirection(LegacyTransforms.vector(drift)));
            net.minecraft.util.math.Vec3d localUp = LegacyTransforms.point(worldToLocal.transformDirection(new Vector3f(0, 1, 0)));
            net.minecraft.util.math.Vec3d down = localUp.normalize().scale(-1);
            curve = HoseCurve.held(HoseCurve.PORT, HoseCurve.WEST, end, down, lag, type.getMaxLength(), 1.0 / BACK_SCALE, inletDirection);
            ground = new HoseGround(wearer.world, camera, LegacyTransforms.world(pose.last().pose()), localUp, HoseRenderer.RADIUS * BACK_SCALE, null);
        } else {
            hoseMotion.release(wearer);
            curve = HoseCurve.hanging(HoseCurve.PORT, HoseCurve.WEST);
        }
        HoseRenderer.draw(pose, buffer.getBuffer(RenderType.entitySolid(HoseRenderer.texture(type))), curve, packedLight, ground);
        pose.popPose();
    }

    /**
     * Swept once per client tick over the player list instead of hooking every
     * entity tick in the level: only players can wear a hookah, and there are a
     * few dozen of them against thousands of entities.
     */
    public static void tickCoalParticles(WorldClient level) {
        for (EntityPlayer player : level.playerEntities) {
            ItemStack stack = player.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
            if (!WornHookah.isHookahStack(stack) || !WornHookah.hasCoal(stack)) continue;
            if (level.rand.nextInt(6) != 0) continue;
            float yaw = (float) Math.toRadians(player.renderYawOffset);
            double px = player.posX + Math.sin(yaw) * 0.42;
            double py = player.posY + player.height * 0.92;
            double pz = player.posZ - Math.cos(yaw) * 0.42;
            level.spawnParticle(EnumParticleTypes.FLAME,
                    px + (level.rand.nextDouble() - 0.5) * 0.12,
                    py + level.rand.nextDouble() * 0.08,
                    pz + (level.rand.nextDouble() - 0.5) * 0.12,
                    0.0,
                    0.015 + level.rand.nextDouble() * 0.02,
                    0.0);
        }
    }

    private static int litBlockLight(int packedLight, int min) {
        int block = Math.max((packedLight >> 4) & 0xF, min);
        int sky = (packedLight >> 20) & 0xF;
        return PoseStack.pack(block, sky);
    }
}
