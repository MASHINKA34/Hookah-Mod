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
import com.hookahmod.registry.ModBlockEntities;
import com.hookahmod.registry.ModBlocks;
import com.hookahmod.registry.ModFluids;
import com.hookahmod.registry.ModItems;
import com.hookahmod.registry.ModMenuTypes;
import com.hookahmod.registry.ModParticles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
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
        ObjModels.register();
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.TOBACCO_CROP.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.MINT_CROP.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.LAVENDER_CROP.get(), RenderType.cutout());
        HookahMod.LOGGER.debug("Registered cutout layers for tobacco, mint and lavender");
        KeyBindingHelper.registerKeyBinding(OPEN);
        MenuScreens.register(ModMenuTypes.HOOKAH.get(), HookahScreen::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.HOOKAH.get(), HookahBlockEntityRenderer::new);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, layers, context) -> {
            if (renderer instanceof PlayerRenderer player) layers.register(new HookahBackLayer(player));
        });
        var mouthpiece = new HookahMouthpieceRenderer();
        BuiltinItemRendererRegistry.INSTANCE.register(ModItems.HOOKAH_MOUTHPIECE.get(), mouthpiece::renderByItem);
        ParticleFactoryRegistry.getInstance().register(ModParticles.COLORED_HOOKAH_SMOKE.get(), ColoredHookahSmokeParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.SOAP_BUBBLE.get(), SoapBubbleParticle.Provider::new);
        var still = ResourceLocation.withDefaultNamespace("block/water_still");
        var flow = ResourceLocation.withDefaultNamespace("block/water_flow");
        var registry = FluidRenderHandlerRegistry.INSTANCE;
        registry.register(ModFluids.SWEET_WATER.get(), ModFluids.FLOWING_SWEET_WATER.get(),
                new SimpleFluidRenderHandler(still, flow, 0xFFF4FBFF));
        registry.register(ModFluids.WHITE_MONSTER.get(), ModFluids.FLOWING_WHITE_MONSTER.get(),
                new SimpleFluidRenderHandler(still, flow, 0xFFE9F8FF));

        ClientTickEvents.END_CLIENT_TICK.register(ClientSetup::tick);
        WorldRenderEvents.START.register(context -> HashishTripManager.updateFrame(context.tickCounter()));
        WorldRenderEvents.BLOCK_OUTLINE.register(HookahOutline::render);
        WorldRenderEvents.AFTER_ENTITIES.register(context -> TripManager.render(context.matrixStack(), context.camera()));
        WorldRenderEvents.END.register(context -> MouthpieceAttachment.afterWorld(context.projectionMatrix()));
        HudRenderCallback.EVENT.register((graphics, timer) -> {
            DrawMeter.render(graphics, timer);
            TripManager.renderScreamer(graphics);
            VideoTripManager.render(graphics);
        });
        HookahMod.LOGGER.info("Hookahs Fabric client registered durationMs={}", (System.nanoTime() - start) / 1_000_000);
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
