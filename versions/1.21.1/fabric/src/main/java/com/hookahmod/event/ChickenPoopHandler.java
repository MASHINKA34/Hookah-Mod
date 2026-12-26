package com.hookahmod.event;

import com.hookahmod.HookahMod;
import com.hookahmod.config.HookahConfig;
import com.hookahmod.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Chicken;

public final class ChickenPoopHandler {
    private ChickenPoopHandler() {}

    public static void syncRegistration() {
        HookahMod.LOGGER.debug("Updated chicken drop chance={}", HookahConfig.chickenPoopChance);
    }

    public static void beforeEgg(Chicken chicken) {
        if (chicken.eggTime != 1 || !(chicken.level() instanceof ServerLevel)) return;
        if (!chicken.isAlive() || chicken.isBaby() || chicken.isChickenJockey()) return;
        if (HookahConfig.chickenPoopChance <= 0 || chicken.getRandom().nextFloat() >= HookahConfig.chickenPoopChance) return;
        HookahMod.LOGGER.debug("Spawning chicken drop pos={} uuid={}", chicken.blockPosition(), chicken.getUUID());
        chicken.spawnAtLocation(ModItems.CHICKEN_POOP.get());
    }
}
