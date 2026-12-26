package com.hookahmod.event;

import com.hookahmod.HookahMod;
import com.hookahmod.effect.ModMobEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HookahMod.MOD_ID)
public final class LegacyMovement {
    private LegacyMovement() {}

    // Players have no jump strength attribute on this version.
    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof PlayerEntity player && player.hasEffect(ModMobEffects.PALPALYCH_TRIP.get())) {
            player.setDeltaMovement(0, 0, 0);
            HookahMod.LOGGER.debug("Prevented jump during hookah trip uuid={}", player.getUUID());
        }
    }
}
