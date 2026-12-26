package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModItems;
import com.hookahmod.smoking.MouthpiecePosition;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

/** The animated socket in the held item, keyed by the actual hand stack. Render-thread only. */
@EventBusSubscriber(modid = HookahMod.MOD_ID, value = Dist.CLIENT)
public final class MouthpieceAttachment {
    record Inlet(Vec3 point, Vec3 outward) {}
    private record Sample(Inlet inlet, long tick) {}
    private static final Map<ItemStack, Sample> THIRD_PERSON = new WeakHashMap<>();
    private static final Map<ItemStack, Sample> FIRST_PERSON = new WeakHashMap<>();
    private static final Matrix4f WORLD_PROJECTION_INVERSE = new Matrix4f();

    private MouthpieceAttachment() {}

    @SubscribeEvent
    public static void afterWorld(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.options.getCameraType().isFirstPerson()
                && mc.player.getItemInHand(MouthpiecePosition.holdingHand(mc.player)).is(ModItems.HOOKAH_MOUTHPIECE.get())) {
            event.getProjectionMatrix().invert(WORLD_PROJECTION_INVERSE);
        }
    }

    static void capture(PoseStack pose, ItemStack stack, ItemDisplayContext view) {
        boolean first = view == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || view == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        if (!first && view != ItemDisplayContext.THIRD_PERSON_LEFT_HAND && view != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        // The socket face is at z = -6 pixels, centered at y = 0.25. Seat the hose just inside it.
        Matrix4f model = pose.last().pose();
        Vector3f center = model.transformPosition(new Vector3f(0, 0.25F / 16F, -5.85F / 16F));
        Vector3f outside = model.transformPosition(new Vector3f(0, 0.25F / 16F, -6.85F / 16F));
        Vec3 point;
        Map<ItemStack, Sample> samples;
        if (first) {
            if (mc.getCameraEntity() != mc.player) return;
            boolean right = view == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
            InteractionHand hand = right == (mc.player.getMainArm() == HumanoidArm.RIGHT)
                    ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            stack = mc.player.getItemInHand(hand);
            if (!stack.is(ModItems.HOOKAH_MOUTHPIECE.get())) return;
            // The hand has a different projection from the world, especially when zooming or sprinting.
            toWorldView(center);
            toWorldView(outside);
            point = new Vec3(center);
            samples = FIRST_PERSON;
        } else {
            point = mc.gameRenderer.getMainCamera().getPosition().add(new Vec3(center));
            samples = THIRD_PERSON;
        }
        Vec3 direction = new Vec3(outside.sub(center)).normalize();
        if (samples.put(stack, new Sample(new Inlet(point, direction), mc.level.getGameTime())) == null) {
            HookahMod.LOGGER.debug("Captured animated mouthpiece inlet view={} tick={} point={} direction={}",
                    view, mc.level.getGameTime(), point, direction);
        }
    }

    private static void toWorldView(Vector3f point) {
        RenderSystem.getModelViewMatrix().transformPosition(point);
        RenderSystem.getProjectionMatrix().transformProject(point);
        WORLD_PROJECTION_INVERSE.transformProject(point);
    }

    static Inlet locate(AbstractClientPlayer player, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        boolean first = player == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson() && !mc.options.hideGui;
        ItemStack held = player.getItemInHand(MouthpiecePosition.holdingHand(player));
        Sample sample = (first ? FIRST_PERSON : THIRD_PERSON).get(held);
        Vec3 hand = MouthpiecePosition.hand(player, partialTick);
        if (sample != null && Math.abs(player.level().getGameTime() - sample.tick) <= 1) {
            Inlet inlet = sample.inlet;
            if (first) {
                Camera camera = mc.gameRenderer.getMainCamera();
                Vec3 point = camera.getPosition().add(new Vec3(camera.rotation().transform(inlet.point.toVector3f())));
                Vec3 outward = new Vec3(camera.rotation().transform(inlet.outward.toVector3f()));
                inlet = new Inlet(point, outward);
            }
            // Inventory previews use UI coordinates and can draw the same stack.
            if (inlet.point.distanceToSqr(hand) < 3.0) return inlet;
        }
        return new Inlet(hand, HoseCurve.DOWN);
    }
}
