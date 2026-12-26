package com.hookahmod.event;

import com.hookahmod.config.HookahConfig;
import com.hookahmod.registry.ModItems;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;


public final class ChickenPoopHandler {


    private static boolean registered;

    private ChickenPoopHandler() {}

    public static synchronized void syncRegistration() {
        boolean wanted = HookahConfig.chickenPoopChance > 0.0f;
        if (wanted == registered) return;
        if (wanted) {
            MinecraftForge.EVENT_BUS.register(ChickenPoopHandler.class);
        } else {
            MinecraftForge.EVENT_BUS.unregister(ChickenPoopHandler.class);
        }
        registered = wanted;
        com.hookahmod.HookahMod.LOGGER.debug("EntityChicken drops listener registered={}", registered);
    }

    @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
    public static void onEntityTick(LivingUpdateEvent event) {
        if (!(event.getEntity() instanceof EntityChicken chicken)) return;
        if (chicken.timeUntilNextEgg != 1 || !(chicken.world instanceof WorldServer)) return;
        if (!chicken.isEntityAlive() || chicken.isChild() || chicken.isChickenJockey()) return;
        if (chicken.getRNG().nextFloat() >= HookahConfig.chickenPoopChance) return;

        chicken.dropItem(ModItems.CHICKEN_POOP.get(), 1);
        com.hookahmod.HookahMod.LOGGER.debug("Chicken drop entity={} pos={}", chicken.getEntityId(), chicken.getPosition());
    }
}
