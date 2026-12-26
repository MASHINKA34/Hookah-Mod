package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.client.particle.ColoredHookahSmokeParticle;
import com.hookahmod.client.particle.SoapBubbleParticle;
import com.hookahmod.client.trip.HashishTripManager;
import com.hookahmod.client.trip.TripManager;
import com.hookahmod.client.trip.VideoTripManager;
import com.hookahmod.item.WornHookah;
import com.hookahmod.network.HookahPackets;
import com.hookahmod.network.NetworkHandler;
import com.hookahmod.network.OpenWornHookahPayload;
import com.hookahmod.registry.ModFluids;
import com.hookahmod.registry.ModMenuTypes;
import com.hookahmod.registry.ModParticles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.render.BlockEntityRendererRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.fabricmc.fabric.api.client.screen.ScreenProviderRegistry;
import com.hookahmod.menu.HookahMenu;
import com.hookahmod.client.legacy.PoseStack;
import com.hookahmod.block.HookahBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

public final class ClientSetup implements ClientModInitializer {
    private static final KeyMapping OPEN = new KeyMapping("key.hookahmod.open_worn_hookah", GLFW.GLFW_KEY_Z,
            "key.categories.hookahmod");

    @Override public void onInitializeClient() {
        long start = System.nanoTime();
        HookahMod.LOGGER.info("Registering Hookahs Fabric client");
        HookahPackets.toClient(new NetworkHandler.Client());
        com.hookahmod.config.LegacyConfigSpec.Client.register();
        ObjModels.register();
        KeyBindingHelper.registerKeyBinding(OPEN);
        ScreenProviderRegistry.INSTANCE.registerFactory(ModMenuTypes.KEY, (id, type, player, data) -> {
            var menu = data.readBoolean() ? new HookahMenu(id, player.inventory, data.readBlockPos())
                    : new HookahMenu(id, player.inventory, player.getUUID());
            HookahMod.LOGGER.debug("Opening client container id={} worn={}", id, menu.isWearable());
            return new HookahScreen(menu, player.inventory, data.readComponent());
        });
        BlockEntityRendererRegistry.INSTANCE.register(HookahBlockEntity.class,
                new HookahBlockEntityRenderer(BlockEntityRenderDispatcher.instance));
        net.fabricmc.fabric.api.resource.ResourceManagerHelper.get(net.minecraft.server.packs.PackType.CLIENT_RESOURCES)
                .registerReloadListener(new net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener() {
                    @Override public net.minecraft.resources.ResourceLocation getFabricId() {
                        return HookahMod.id("mouthpiece_geometry");
                    }

                    @Override public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager resources) {
                        HookahMouthpieceRenderer.reload();
                    }
                });
        ParticleFactoryRegistry.getInstance().register(ModParticles.COLORED_HOOKAH_SMOKE.get(), ColoredHookahSmokeParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.SOAP_BUBBLE.get(), SoapBubbleParticle.Provider::new);

        LegacyFluidRenderer.register(ModFluids.SWEET_WATER.get(), ModFluids.FLOWING_SWEET_WATER.get(),
                0xFFF4FBFF);
        LegacyFluidRenderer.register(ModFluids.WHITE_MONSTER.get(), ModFluids.FLOWING_WHITE_MONSTER.get(),
                0xFFE9F8FF);

        ClientTickEvents.END_CLIENT_TICK.register(ClientSetup::tick);
        HookahMod.LOGGER.info("Hookahs Fabric client registered durationMs={}", (System.nanoTime() - start) / 1_000_000);
    }

    public static void renderHud(float timer) {
        PoseStack graphics = new PoseStack();
        DrawMeter.render(graphics, timer);
        TripManager.renderScreamer(graphics);
        VideoTripManager.render(graphics);
    }

    private static void tick(Minecraft mc) {
        while (OPEN.consumeClick()) {
            if (mc.player != null && WornHookah.isHookahStack(mc.player.getItemBySlot(EquipmentSlot.CHEST))) {
                NetworkHandler.sendToServer(new OpenWornHookahPayload());
            }
        }
        MouthpieceDrawPose.tick(mc);
        if (mc.level == null) com.hookahmod.event.ActiveSessions.client().clear();
        else if (!mc.isPaused()) HookahBackLayer.tickCoalParticles(mc.level);
        HookahSmokingSound.tickLocal();
        TripManager.tick();
        HashishTripManager.tick();
        VideoTripManager.tick();
    }

    public static void pose(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
        InteractionHand hand = entity.getMainArm() == arm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (MouthpieceDrawPose.armPose(entity, hand, entity.getItemInHand(hand)) != null) {
            MouthpieceDrawPose.poseArm(model, entity, arm);
        }
    }
}
