package com.hookahmod.client;

import com.hookahmod.HookahMod;

import com.hookahmod.network.OpenWornHookahPayload;
import com.hookahmod.item.WornHookah;
import com.hookahmod.client.particle.SoapBubbleParticle;
import com.hookahmod.client.trip.HashishTripManager;
import com.hookahmod.client.trip.TripManager;
import com.hookahmod.client.trip.VideoTripManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumHandSide;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import com.hookahmod.network.NetworkHandler;

import com.hookahmod.registry.ModItems;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

@EventBusSubscriber(modid = HookahMod.MOD_ID, value = Side.CLIENT)
public final class ClientSetup {
    private static final KeyBinding OPEN_WORN_HOOKAH = new KeyBinding(
            "key.hookahmod.open_worn_hookah", org.lwjgl.input.Keyboard.KEY_Z, "key.categories.hookahmod");

    private ClientSetup() {}

    @SubscribeEvent public static void registerModels(net.minecraftforge.client.event.ModelRegistryEvent event) {
        int count = 0;
        for (var item : net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS) {
            var id = item.getRegistryName();
            if (id != null && id.getNamespace().equals(HookahMod.MOD_ID)) {
                net.minecraftforge.client.model.ModelLoader.setCustomModelResourceLocation(item, 0,
                        new ModelResourceLocation(id, "inventory"));
                count++;
            }
        }
        ModItems.HOOKAH_MOUTHPIECE.get().setTileEntityItemStackRenderer(new ForgeMouthpieceRenderer());
        HookahMod.LOGGER.info("Registered item models count={}", count);
    }

    public static void setup() {
        ClientRegistry.registerKeyBinding(OPEN_WORN_HOOKAH);
        ClientRegistry.bindTileEntitySpecialRenderer(com.hookahmod.block.HookahBlockEntity.class,
                new HookahBlockEntityRenderer(net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher.instance));
        var skins = Minecraft.getMinecraft().getRenderManager().getSkinMap();
        skins.forEach((skin, renderer) -> {
            if (renderer.getMainModel().getClass() == net.minecraft.client.model.ModelPlayer.class) {
                ObfuscationReflectionHelper.setPrivateValue(net.minecraft.client.renderer.entity.RenderLivingBase.class,
                        renderer, new MouthpiecePlayerModel("slim".equals(skin)), "field_77045_g");
            } else {
                HookahMod.LOGGER.warn("Keeping custom player model skin={} type={}", skin, renderer.getMainModel().getClass());
            }
            renderer.addLayer(new HookahBackLayer(renderer));
        });
        HookahMod.LOGGER.info("Registered worn hookah key, renderers and layers skinCount={}", skins.size());
    }

    @SubscribeEvent public static void disconnected(net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        Minecraft.getMinecraft().addScheduledTask(com.hookahmod.config.HookahConfig.SPEC::restore);
    }

    @SubscribeEvent public static void world(net.minecraftforge.client.event.RenderWorldLastEvent event) {
        TripManager.render(new com.hookahmod.client.legacy.PoseStack(), LegacyView.current());
        MouthpieceAttachment.afterWorld(com.hookahmod.client.legacy.PoseStack.projection());
    }

    @SubscribeEvent public static void outline(net.minecraftforge.client.event.DrawBlockHighlightEvent event) {
        HookahOutline.render(event);
    }

    @SubscribeEvent public static void fov(EntityViewRenderEvent.FOVModifier event) {
        TripManager.computeFov(event);
        HashishTripManager.computeFov(event);
    }

    @SubscribeEvent public static void angles(EntityViewRenderEvent.CameraSetup event) {
        TripManager.cameraAngles(event);
        HashishTripManager.cameraAngles(event);
    }

    @SubscribeEvent public static void fog(EntityViewRenderEvent.FogColors event) {
        TripManager.fogColor(event);
    }

    @SubscribeEvent public static void frame(net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent frame) {
        if (frame.phase == net.minecraftforge.fml.common.gameevent.TickEvent.Phase.START) HashishTripManager.updateFrame(frame.renderTickTime);
    }

    @SubscribeEvent public static void overlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.ALL) {
            renderHud(new com.hookahmod.client.legacy.PoseStack(), event.getPartialTicks());
        }
    }

    public static void renderHud(com.hookahmod.client.legacy.PoseStack graphics, float timer) {
        DrawMeter.render(graphics, timer);
        TripManager.renderScreamer(graphics);
        VideoTripManager.render(graphics);
    }

    public static void pose(ModelBiped model, EntityLivingBase entity, EnumHandSide arm) {
        EnumHand hand = entity.getPrimaryHand() == arm ? EnumHand.MAIN_HAND : EnumHand.OFF_HAND;
        if (MouthpieceDrawPose.armPose(entity, hand, entity.getHeldItem(hand)) != null) {
            MouthpieceDrawPose.poseArm(model, entity, arm);
        }
    }

    @SubscribeEvent public static void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;
        while (OPEN_WORN_HOOKAH.isPressed()) {
            if (WornHookah.isHookahStack(mc.player.getItemStackFromSlot(EntityEquipmentSlot.CHEST))) {
                HookahMod.LOGGER.debug("Opening worn hookah player={}", mc.player.getUniqueID());
                NetworkHandler.sendToServer(new OpenWornHookahPayload());
            }
        }
    }

    @SubscribeEvent public static void onClientTick(ClientTickEvent event) {
        if (event.phase != net.minecraftforge.fml.common.gameevent.TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        MouthpieceDrawPose.tick(mc);
        if (mc.world == null) com.hookahmod.event.ActiveSessions.client().clear();
        else if (!mc.isGamePaused()) HookahBackLayer.tickCoalParticles(mc.world);
        HookahSmokingSound.tickLocal();
        TripManager.tick();
        HashishTripManager.tick();
        VideoTripManager.tick();
    }
}
