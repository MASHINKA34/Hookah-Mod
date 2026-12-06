package com.hookahmod.client;

import com.hookahmod.smoking.MouthpiecePosition;
import com.hookahmod.block.HookahBlock;
import com.hookahmod.item.HookahHoseType;
import com.hookahmod.item.HookahTier;
import com.hookahmod.item.WornHookah;
import com.hookahmod.registry.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.UUID;

public class HookahBackLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    private final HoseMotion hoseMotion = new HoseMotion();

    private static final float BACK_SCALE = 0.58F;
    private static final float BACK_X = -BACK_SCALE * 0.5F;
    private static final float BACK_Y = 0.82F;
    private static final float BACK_Z = 0.54F;

    public HookahBackLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack stack = player.getItemBySlot(EquipmentSlot.CHEST);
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
            HookahBlockEntityRenderer.renderCoals(pose, buffer, OverlayTexture.NO_OVERLAY, Direction.NORTH,
                    player.level().getGameTime() + partialTick);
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
        getParentModel().body.translateAndRotate(pose);
        pose.translate(BACK_X, BACK_Y, BACK_Z);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(180.0F));
        pose.scale(BACK_SCALE, BACK_SCALE, BACK_SCALE);
    }

    private void renderHookahBlockModel(PoseStack pose, MultiBufferSource buffer, int packedLight, boolean lit, HookahTier tier) {
        pose.pushPose();
        applyBackHookahTransform(pose);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                ModBlocks.HOOKAH.get().defaultBlockState().setValue(HookahBlock.HAS_COAL, lit).setValue(HookahBlock.TIER, tier),
                pose,
                buffer,
                packedLight,
                OverlayTexture.NO_OVERLAY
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
        if (holder != null && wearer.level().getPlayerByUUID(holder) instanceof AbstractClientPlayer player) {
            Matrix4f worldToLocal = new Matrix4f(pose.last().pose()).invert();
            Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            MouthpieceAttachment.Inlet inlet = MouthpieceAttachment.locate(player, partialTick);
            Vec3 end = new Vec3(worldToLocal.transformPosition(inlet.point().subtract(camera).toVector3f()));
            Vec3 inletDirection = new Vec3(worldToLocal.transformDirection(inlet.outward().toVector3f())).normalize();
            // The spring is tracked in world space so turning the camera cannot set the hose swinging.
            Vec3 target = wearer.getPosition(1).lerp(MouthpiecePosition.hand(player, 1), 0.60);
            Vec3 drift = hoseMotion.offset(wearer, holder, wearer.level().getGameTime(), partialTick, target);
            Vec3 lag = new Vec3(worldToLocal.transformDirection(drift.toVector3f()));
            Vec3 localUp = new Vec3(worldToLocal.transformDirection(new Vector3f(0, 1, 0)));
            Vec3 down = localUp.normalize().reverse();
            curve = HoseCurve.held(HoseCurve.PORT, HoseCurve.WEST, end, down, lag, type.getMaxLength(), 1.0 / BACK_SCALE, inletDirection);
            ground = new HoseGround(wearer.level(), camera, pose.last().pose(), localUp, HoseRenderer.RADIUS * BACK_SCALE, null);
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
    public static void tickCoalParticles(ClientLevel level) {
        for (Player player : level.players()) {
            ItemStack stack = player.getItemBySlot(EquipmentSlot.CHEST);
            if (!WornHookah.isHookahStack(stack) || !WornHookah.hasCoal(stack)) continue;
            if (level.random.nextInt(6) != 0) continue;
            float yaw = (float) Math.toRadians(player.yBodyRot);
            double px = player.getX() + Math.sin(yaw) * 0.42;
            double py = player.getY() + player.getBbHeight() * 0.92;
            double pz = player.getZ() - Math.cos(yaw) * 0.42;
            level.addParticle(ParticleTypes.SMALL_FLAME,
                    px + (level.random.nextDouble() - 0.5) * 0.12,
                    py + level.random.nextDouble() * 0.08,
                    pz + (level.random.nextDouble() - 0.5) * 0.12,
                    0.0,
                    0.015 + level.random.nextDouble() * 0.02,
                    0.0);
        }
    }

    private static int litBlockLight(int packedLight, int min) {
        int block = Math.max((packedLight >> 4) & 0xF, min);
        int sky = (packedLight >> 20) & 0xF;
        return LightTexture.pack(block, sky);
    }
}
