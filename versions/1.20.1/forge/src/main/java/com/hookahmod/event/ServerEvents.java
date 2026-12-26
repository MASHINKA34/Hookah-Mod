package com.hookahmod.event;

import com.hookahmod.recipe.WhiteMonsterBrewingRecipe;
import com.hookahmod.recipe.SweetWaterBrewingRecipe;
import com.hookahmod.smoking.IntoxicationState;
import com.hookahmod.registry.ModItems;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;

public final class ServerEvents {
    private ServerEvents() {}

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ServerGameplay.tick(event.getServer());
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) IntoxicationState.sync(player);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) IntoxicationState.sync(player);
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ServerGameplay.release(player, false);
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ServerGameplay.release(player, false);
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ServerGameplay.release(player, true);
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ServerGameplay.equipment(player, event.getSlot(), event.getTo());
    }

    public static void registerBrewingRecipes() {
        com.hookahmod.HookahMod.LOGGER.info("Registering hookah brewing recipes and compostable seeds");
        BrewingRecipeRegistry.addRecipe(new SweetWaterBrewingRecipe());
        BrewingRecipeRegistry.addRecipe(new WhiteMonsterBrewingRecipe(ServerGameplay.coffeeIngredient()));
        ComposterBlock.COMPOSTABLES.put(ModItems.TOBACCO_SEED.get(), .3f);
        ComposterBlock.COMPOSTABLES.put(ModItems.MINT_SEED.get(), .3f);
        ComposterBlock.COMPOSTABLES.put(ModItems.LAVENDER_SEED.get(), .3f);
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        InteractionResult result = ServerGameplay.placeWorn(event.getEntity(), event.getHand(), event.getHitVec());
        if (result.consumesAction()) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        InteractionResult result = ServerGameplay.interact(event.getEntity(), event.getHand(), event.getTarget());
        if (result.consumesAction()) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        ServerGameplay.stop(event.getServer());
    }
}
