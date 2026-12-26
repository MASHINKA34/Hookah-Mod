package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModItems;
import com.hookahmod.smoking.MouthpiecePosition;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

/** Client-side pose driven by the vanilla, multiplayer-synchronized active hand. */
public final class MouthpieceDrawPose {
    public static final EnumProxy<HumanoidModel.ArmPose> INHALE = new EnumProxy<>(HumanoidModel.ArmPose.class,
            false, (IArmPoseTransformer) MouthpieceDrawPose::poseArm);

    private static final Map<LivingEntity, Motion> MOTIONS = new WeakHashMap<>();
    private static final Map<ItemStack, Wrist> WRISTS = new WeakHashMap<>();
    // End of the angled bite piece in the item's local Blockbench pixels.
    private static final Vector3f TIP = new Vector3f(0, 0.825f, 6.87f);
    private static final float TIP_LENGTH = TIP.length();
    private static final Quaternionf REST_WRIST = new Quaternionf().rotationX(-20 * Mth.DEG_TO_RAD);

    private MouthpieceDrawPose() {}

    static final class Motion {
        private static final int RAISE_TICKS = 7;
        private static final int LOWER_TICKS = 6;
        private final InteractionHand hand;
        private boolean drawing;
        private float previous, current;

        Motion(InteractionHand hand) { this.hand = hand; }

        void advance(boolean drawing) {
            this.drawing = drawing;
            previous = current;
            current = Mth.clamp(current + (drawing ? 1f / RAISE_TICKS : -1f / LOWER_TICKS), 0, 1);
        }

        float amount(float partialTick) {
            float t = Mth.lerp(partialTick, previous, current);
            return t * t * (3 - 2 * t);
        }
    }

    private record Wrist(HumanoidArm side, long tick, Quaternionf rotation, float slide) {}
    record Grip(Quaternionf arm, Quaternionf wrist, float slide) {}

    static void tick(Minecraft mc) {
        if (mc.level == null) {
            MOTIONS.clear();
            WRISTS.clear();
            return;
        }
        if (mc.isPaused()) return;
        for (AbstractClientPlayer player : mc.level.players()) {
            boolean drawing = MouthpiecePosition.isDrawing(player);
            Motion motion = MOTIONS.get(player);
            if (drawing && (motion == null || motion.hand != player.getUsedItemHand())) {
                motion = new Motion(player.getUsedItemHand());
                MOTIONS.put(player, motion);
            }
            if (motion == null) continue;
            if (drawing != motion.drawing) {
                HookahMod.LOGGER.debug("Mouthpiece draw player={} hand={} drawing={} progress={} tick={}",
                        player.getUUID(), motion.hand, drawing, motion.current, mc.level.getGameTime());
            }
            motion.advance(drawing);
            if (!player.getItemInHand(motion.hand).is(ModItems.HOOKAH_MOUTHPIECE.get())
                    || (motion.previous == 0 && motion.current == 0)) MOTIONS.remove(player);
        }
    }

    static HumanoidModel.ArmPose armPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
        Motion motion = MOTIONS.get(entity);
        if (motion != null && motion.hand == hand) return INHALE.getValue();
        WRISTS.remove(stack);
        return null;
    }

    static float firstPersonAmount(AbstractClientPlayer player, HumanoidArm arm, float partialTick) {
        Motion motion = MOTIONS.get(player);
        if (motion == null || (motion.hand == InteractionHand.MAIN_HAND) != (arm == player.getMainArm())) return 0;
        return motion.amount(partialTick);
    }

    private static void poseArm(HumanoidModel<?> model, LivingEntity entity, HumanoidArm side) {
        Motion motion = MOTIONS.get(entity);
        if (motion == null || !(entity instanceof AbstractClientPlayer player)) return;
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        float amount = motion.amount(partialTick);
        int sign = side == HumanoidArm.RIGHT ? 1 : -1;
        boolean slim = player.getSkin().model() == PlayerSkin.Model.SLIM;
        Grip target = grip(sign, slim, model.crouching, model.head.yRot, model.head.xRot);
        ModelPart arm = side == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
        Quaternionf restArm = new Quaternionf().rotationX(arm.xRot * 0.5f - Mth.PI / 10);
        Vector3f angles = restArm.slerp(target.arm, amount).getEulerAnglesZYX(new Vector3f());
        // Vanilla applies crouching and idle arm bob immediately after the arm-pose callback.
        arm.setRotation(angles.x - (model.crouching ? 0.4f * amount : 0), angles.y, angles.z);
        AnimationUtils.bobModelPart(arm, entity.tickCount + partialTick, -sign * amount);
        WRISTS.put(player.getItemInHand(motion.hand), new Wrist(side, player.level().getGameTime(),
                new Quaternionf(REST_WRIST).slerp(target.wrist, amount), target.slide * amount));
    }

    static void applyWrist(PoseStack pose, ItemStack stack, HumanoidArm side) {
        Wrist wrist = WRISTS.get(stack);
        var level = Minecraft.getInstance().level;
        if (wrist == null || wrist.side != side || level == null || Math.abs(level.getGameTime() - wrist.tick) > 1) {
            pose.mulPose(REST_WRIST);
            return;
        }
        pose.mulPose(wrist.rotation);
        float shift = wrist.slide / (16 * TIP_LENGTH);
        pose.translate(0, TIP.y * shift, TIP.z * shift);
    }

    /** Shoulder, grip and lips form a triangle. Solve it in player-model pixels, then aim the bite at the lips. */
    static Grip grip(int sign, boolean slim, boolean crouching, float headYaw, float headPitch) {
        Quaternionf head = new Quaternionf().rotationYXZ(headYaw, headPitch, 0);
        Vector3f shoulder = new Vector3f(-sign * (slim ? 4.5f : 5f), crouching ? 5.2f : 2f, 0);
        Vector3f mouth = head.transform(new Vector3f(-sign * 0.4f, -1.75f, -4.25f))
                .add(0, crouching ? 4.2f : 0, 0).sub(shoulder);
        Vector3f axis = new Vector3f(mouth).normalize();
        // Minecraft's item-in-hand layer puts the grip here relative to the arm pivot.
        Vector3f restGrip = new Vector3f(-sign, 10, -2.16f);
        float reach = restGrip.length();
        float span = Mth.clamp(mouth.length(), reach - TIP_LENGTH + 0.001f, reach + TIP_LENGTH - 0.001f);
        float along = (reach * reach + span * span - TIP.lengthSquared()) / (2 * span);
        Vector3f forward = head.transform(new Vector3f(-sign * 0.2f, 0.25f, -1));
        forward.fma(-forward.dot(axis), axis);
        if (forward.lengthSquared() < 0.0001f) {
            forward.set(0, Math.abs(axis.y) < 0.9f ? 1 : 0, Math.abs(axis.y) < 0.9f ? 0 : 1);
            forward.fma(-forward.dot(axis), axis);
        }
        float height = Mth.sqrt(Math.max(0, reach * reach - along * along));
        Vector3f grip = new Vector3f(axis).mul(along).fma(height, forward.normalize());
        Quaternionf arm = new Quaternionf().rotationTo(restGrip.normalize(), new Vector3f(grip).normalize());
        Quaternionf handFrame = new Quaternionf(arm).rotateX(-Mth.HALF_PI).rotateY(Mth.PI);
        Vector3f toLips = mouth.sub(grip);
        // When looking back over the shoulder the hand slides a little along the grip.
        float slide = toLips.length() - TIP_LENGTH;
        Vector3f tipDirection = handFrame.transformInverse(toLips.normalize());
        Vector3f restTip = REST_WRIST.transform(new Vector3f(TIP).normalize());
        Quaternionf wrist = new Quaternionf().rotationTo(restTip, tipDirection).mul(REST_WRIST);
        return new Grip(arm, wrist, slide);
    }
}
