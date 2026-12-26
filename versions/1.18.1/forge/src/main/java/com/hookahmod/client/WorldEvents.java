package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.client.trip.TripManager;
import net.minecraftforge.common.MinecraftForge;

final class WorldEvents {
    private WorldEvents() {}

    static void register() {
        HookahMod.LOGGER.debug("Registering hookah world rendering");
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.RenderLevelLastEvent event) -> {
            var camera = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera();
            TripManager.render(event.getPoseStack(), camera);
            MouthpieceAttachment.afterWorld(event.getProjectionMatrix());
        });
    }
}
