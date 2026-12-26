package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModBlockEntities;
import com.hookahmod.registry.ModBlocks;
import com.hookahmod.registry.ModItems;
import com.hookahmod.registry.ModFluids;
import com.hookahmod.registry.ModMenuTypes;
import com.hookahmod.registry.ModParticles;
import com.hookahmod.network.OpenWornHookahPayload;
import com.hookahmod.item.WornHookah;
import com.hookahmod.client.particle.ColoredHookahSmokeParticle;
import com.hookahmod.client.particle.HookahBreakParticles;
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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import com.hookahmod.network.NetworkHandler;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = HookahMod.MOD_ID, value = Dist.CLIENT)
public final class ClientSetup {

    private static final KeyMapping OPEN_WORN_HOOKAH = new KeyMapping(
            "key.hookahmod.open_worn_hookah",
            GLFW.GLFW_KEY_Z,
            "key.categories.hookahmod"
    );

    private ClientSetup() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        NeoForge.EVENT_BUS.addListener(ClientSetup::onKeyInput);
        NeoForge.EVENT_BUS.addListener(ClientSetup::onClientTick);
        NeoForge.EVENT_BUS.addListener(HookahOutline::render);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderLevelStageEvent e) -> {
            if (e.getStage() == net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
                TripManager.render(e.getPoseStack(), e.getCamera());
            }
            if (e.getStage() == net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_LEVEL) {
                MouthpieceAttachment.afterWorld(e.getProjectionMatrix());
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderGuiEvent.Post e) -> TripManager.renderScreamer(e.getGuiGraphics()));
        NeoForge.EVENT_BUS.addListener(TripManager::computeFov);
        NeoForge.EVENT_BUS.addListener(TripManager::cameraAngles);
        NeoForge.EVENT_BUS.addListener(TripManager::fogColor);
        NeoForge.EVENT_BUS.addListener(HashishTripManager::computeFov);
        NeoForge.EVENT_BUS.addListener(HashishTripManager::cameraAngles);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderFrameEvent.Pre e) -> HashishTripManager.updateFrame(e.getPartialTick()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderGuiEvent.Post e) -> VideoTripManager.render(e.getGuiGraphics()));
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
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) renderer.addLayer(new HookahBackLayer(renderer));
        }
    }

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.HOOKAH.get(), HookahScreen::new);
    }

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerBelow(VanillaGuiLayers.SELECTED_ITEM_NAME, DrawMeter.LAYER, DrawMeter::render);
        HookahMod.LOGGER.info("Registered mouthpiece draw meter layer={} below={}", DrawMeter.LAYER, VanillaGuiLayers.SELECTED_ITEM_NAME);
    }

    @SubscribeEvent
    public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.COLORED_HOOKAH_SMOKE.get(), ColoredHookahSmokeParticle.Provider::new);
        event.registerSpriteSet(ModParticles.SOAP_BUBBLE.get(), SoapBubbleParticle.Provider::new);
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerBlock(new HookahBreakParticles(), ModBlocks.HOOKAH.get(), ModBlocks.HOOKAH_UPPER.get(),
                ModBlocks.WHITE_MONSTER.get(), ModBlocks.EMPTY_WHITE_MONSTER.get());
        HookahMod.LOGGER.debug("Registered bounded break particles for hookahs and full and empty cans");
        event.registerItem(new IClientItemExtensions() {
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
        }, ModItems.HOOKAH_MOUTHPIECE.get());
        event.registerFluidType(fluidExtensions(0xFFF4FBFF), ModFluids.SWEET_WATER_TYPE.get());
        event.registerFluidType(fluidExtensions(0xFFE9F8FF), ModFluids.WHITE_MONSTER_TYPE.get());
    }

    private static IClientFluidTypeExtensions fluidExtensions(int tintColor) {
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

    private static void onClientTick(ClientTickEvent.Post event) {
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
