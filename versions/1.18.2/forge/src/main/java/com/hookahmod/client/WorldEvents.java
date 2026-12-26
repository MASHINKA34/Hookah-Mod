package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.client.trip.TripManager;
import net.minecraftforge.common.MinecraftForge;

final class WorldEvents {
    private WorldEvents() {}

    static void register() {
        HookahMod.LOGGER.debug("Registering hookah world rendering");
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.RenderLevelStageEvent e) -> {
            if (e.getStage() == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                TripManager.render(e.getPoseStack(), e.getCamera());
            }
            if (e.getStage() == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_WEATHER) {
                MouthpieceAttachment.afterWorld(e.getProjectionMatrix());
            }
        });
    }
}
