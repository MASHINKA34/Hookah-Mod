package com.hookahmod.event;

import com.hookahmod.config.HookahConfig;
import com.hookahmod.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;

import java.util.function.Consumer;

public final class ChickenPoopHandler {

    private static final Consumer<LivingTickEvent> LISTENER = ChickenPoopHandler::onEntityTick;

    private static boolean registered;

    private ChickenPoopHandler() {}

    public static synchronized void syncRegistration() {
        boolean wanted = HookahConfig.chickenPoopChance > 0.0f;
        if (wanted == registered) return;
        if (wanted) {
            MinecraftForge.EVENT_BUS.addListener(LISTENER);
        } else {
            MinecraftForge.EVENT_BUS.unregister(LISTENER);
        }
        registered = wanted;
        com.hookahmod.HookahMod.LOGGER.debug("Chicken drops listener registered={}", registered);
    }

    private static void onEntityTick(LivingTickEvent event) {
        if (!(event.getEntity() instanceof Chicken chicken)) return;
        if (chicken.eggTime != 1 || !(chicken.level() instanceof ServerLevel)) return;
        if (!chicken.isAlive() || chicken.isBaby() || chicken.isChickenJockey()) return;
        if (chicken.getRandom().nextFloat() >= HookahConfig.chickenPoopChance) return;

        chicken.spawnAtLocation(ModItems.CHICKEN_POOP.get());
    }
}
