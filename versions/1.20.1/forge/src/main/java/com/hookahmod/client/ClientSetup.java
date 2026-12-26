package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModBlockEntities;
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
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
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
        // Register before HumanoidModel caches its enum switch table on the first rendered player.
        var inhale = ArmPoses.inhale();
        HookahMod.LOGGER.info("Registered hookah arm pose name={} index={}", inhale.name(), inhale.ordinal());
        event.enqueueWork(() -> net.minecraft.client.gui.screens.MenuScreens.register(ModMenuTypes.HOOKAH.get(), HookahScreen::new));
        MinecraftForge.EVENT_BUS.addListener(ClientSetup::onKeyInput);
        MinecraftForge.EVENT_BUS.addListener(ClientSetup::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(HookahOutline::render);
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.RenderLevelStageEvent e) -> {
            if (e.getStage() == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
                TripManager.render(e.getPoseStack(), e.getCamera());
            }
            if (e.getStage() == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_LEVEL) {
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
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.RenderGuiEvent.Post frame) ->
                renderHud(frame.getGuiGraphics(), frame.getPartialTick()));
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_WORN_HOOKAH);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.HOOKAH.get(), HookahBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            PlayerRenderer renderer = event.getPlayerSkin(skin);
            if (renderer != null) renderer.addLayer(new HookahBackLayer(renderer));
        }
    }

    @SubscribeEvent
    public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.COLORED_HOOKAH_SMOKE.get(), ColoredHookahSmokeParticle.Provider::new);
        event.registerSpriteSet(ModParticles.SOAP_BUBBLE.get(), SoapBubbleParticle.Provider::new);
    }

    public static IClientItemExtensions mouthpieceExtensions() {
        HookahMod.LOGGER.debug("Binding Forge mouthpiece renderer");
        return new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;

            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                return MouthpieceDrawPose.armPose(entity, hand, stack);
            }

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new HookahMouthpieceRenderer();
                return renderer;
            }
        };
    }

    public static void renderHud(net.minecraft.client.gui.GuiGraphics graphics, float timer) {
        DrawMeter.render(graphics, timer);
        TripManager.renderScreamer(graphics);
        VideoTripManager.render(graphics);
    }

    public static IClientFluidTypeExtensions fluidExtensions(int tintColor) {
        return new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return ResourceLocation.withDefaultNamespace("block/water_still");
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return ResourceLocation.withDefaultNamespace("block/water_flow");
            }

            @Override
            public int getTintColor() {
                return tintColor;
            }
        };
    }

    private static void onKeyInput(InputEvent.Key event) {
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
