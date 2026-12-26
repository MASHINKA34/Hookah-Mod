package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModBlockEntities;
import com.hookahmod.registry.ModBlocks;
import com.hookahmod.registry.ModMenuTypes;
import com.hookahmod.registry.ModParticles;
import com.hookahmod.network.OpenWornHookahPayload;
import com.hookahmod.item.WornHookah;
import com.hookahmod.client.particle.ColoredHookahSmokeParticle;
import com.hookahmod.client.particle.SoapBubbleParticle;
import com.hookahmod.client.trip.HashishTripManager;
import com.hookahmod.client.trip.TripManager;
import com.hookahmod.client.trip.VideoTripManager;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.client.IItemRenderProperties;
import net.minecraftforge.common.MinecraftForge;
import com.hookahmod.network.NetworkHandler;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = HookahMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ClientSetup {

    private static final KeyMapping OPEN_WORN_HOOKAH = new KeyMapping(
            "key.hookahmod.open_worn_hookah",
            GLFW.GLFW_KEY_Z,
            "key.categories.hookahmod"
    );

    private ClientSetup() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            net.minecraftforge.client.ClientRegistry.registerKeyBinding(OPEN_WORN_HOOKAH);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.TOBACCO_CROP.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.MINT_CROP.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.LAVENDER_CROP.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.LUXURY_HOOKAH_PREVIEW.get(), RenderType.translucent());
            net.minecraft.client.gui.screens.MenuScreens.register(ModMenuTypes.HOOKAH.get(), HookahScreen::new);
            HookahMod.LOGGER.info("Registered hookah screen, worn hookah key and render layers");
        });
        MinecraftForge.EVENT_BUS.addListener(ClientSetup::onKeyInput);
        MinecraftForge.EVENT_BUS.addListener(ClientSetup::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(HookahOutline::render);
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.RenderLevelStageEvent e) -> {
            if (e.getStage() == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                TripManager.render(e.getPoseStack(), e.getCamera());
            }
            if (e.getStage() == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_WEATHER) {
                MouthpieceAttachment.afterWorld(e.getProjectionMatrix());
            }
        });
        MinecraftForge.EVENT_BUS.addListener(TripManager::computeFov);
        MinecraftForge.EVENT_BUS.addListener(TripManager::cameraAngles);
        MinecraftForge.EVENT_BUS.addListener(TripManager::fogColor);
        MinecraftForge.EVENT_BUS.addListener(HashishTripManager::computeFov);
        MinecraftForge.EVENT_BUS.addListener(HashishTripManager::cameraAngles);
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.RenderTickEvent frame) -> {
            if (frame.phase == net.minecraftforge.event.TickEvent.Phase.START) HashishTripManager.updateFrame(frame.renderTickTime);
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.RenderGameOverlayEvent.Post frame) -> {
            if (frame.getType() == net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType.ALL) {
                renderHud(frame.getMatrixStack(), frame.getPartialTicks());
            }
        });
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.HOOKAH.get(), HookahBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) renderer.addLayer(new HookahBackLayer(renderer));
        }
    }

    @SubscribeEvent
    public static void onRegisterParticles(ParticleFactoryRegisterEvent event) {
        Minecraft.getInstance().particleEngine.register(ModParticles.COLORED_HOOKAH_SMOKE.get(), ColoredHookahSmokeParticle.Provider::new);
        Minecraft.getInstance().particleEngine.register(ModParticles.SOAP_BUBBLE.get(), SoapBubbleParticle.Provider::new);
    }

    public static IItemRenderProperties mouthpieceExtensions() {
        HookahMod.LOGGER.debug("Binding Forge mouthpiece renderer");
        return new IItemRenderProperties() {
            private BlockEntityWithoutLevelRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getItemStackRenderer() {
                if (renderer == null) renderer = new HookahMouthpieceRenderer();
                return renderer;
            }
        };
    }

    public static void renderHud(com.mojang.blaze3d.vertex.PoseStack graphics, float timer) {
        DrawMeter.render(graphics, timer);
        TripManager.renderScreamer(graphics);
        VideoTripManager.render(graphics);
    }

    public static void pose(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
        InteractionHand hand = entity.getMainArm() == arm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (MouthpieceDrawPose.armPose(entity, hand, entity.getItemInHand(hand)) != null) {
            MouthpieceDrawPose.poseArm(model, entity, arm);
        }
    }

    private static void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        while (OPEN_WORN_HOOKAH.consumeClick()) {
            if (WornHookah.isHookahStack(mc.player.getItemBySlot(EquipmentSlot.CHEST))) {
                NetworkHandler.sendToServer(new OpenWornHookahPayload());
            }
        }
    }

    private static void onClientTick(ClientTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        MouthpieceDrawPose.tick(mc);
        if (mc.level == null) com.hookahmod.event.ActiveSessions.client().clear();
        else if (!mc.isPaused()) HookahBackLayer.tickCoalParticles(mc.level);
        HookahSmokingSound.tickLocal();
        TripManager.tick();
        HashishTripManager.tick();
        VideoTripManager.tick();
    }
}
