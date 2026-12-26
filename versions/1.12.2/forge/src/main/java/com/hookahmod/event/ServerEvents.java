package com.hookahmod.event;

import com.hookahmod.recipe.WhiteMonsterBrewingRecipe;
import com.hookahmod.smoking.IntoxicationState;
import com.hookahmod.registry.ModItems;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumActionResult;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ServerTickEvent;

public final class ServerEvents {
    private ServerEvents() {}

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ServerGameplay.tick(net.minecraftforge.fml.common.FMLCommonHandler.instance().getMinecraftServerInstance());
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP player) {
            com.hookahmod.network.NetworkHandler.sendSettings(player);
            IntoxicationState.sync(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.player instanceof EntityPlayerMP player) IntoxicationState.sync(player);
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof EntityPlayerMP player) ServerGameplay.release(player, false);
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.player instanceof EntityPlayerMP player) ServerGameplay.release(player, false);
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.player instanceof EntityPlayerMP player) ServerGameplay.release(player, true);
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof EntityPlayerMP player) ServerGameplay.equipment(player, event.getSlot(), event.getTo());
    }

    public static net.minecraft.item.ItemStack coffeeIngredient() { return ServerGameplay.coffeeIngredient(); }

    public static void registerBrewingRecipes() {
        com.hookahmod.HookahMod.LOGGER.info("Registering hookah brewing recipes");
        BrewingOrder.registerSweetWater();
        BrewingRecipeRegistry.addRecipe(new WhiteMonsterBrewingRecipe(ServerGameplay.coffeeIngredient()));
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        EnumActionResult result = LegacyPlacement.place(event);
        if ((result == net.minecraft.util.EnumActionResult.SUCCESS)) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        EnumActionResult result = ServerGameplay.interact(event.getEntityPlayer(), event.getHand(), event.getTarget());
        if ((result == net.minecraft.util.EnumActionResult.SUCCESS)) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }

    public static void stop(net.minecraft.server.MinecraftServer server) {
        ServerGameplay.stop(server);
    }

    @SubscribeEvent(priority = net.minecraftforge.fml.common.eventhandler.EventPriority.LOWEST)
    public static void onBaseBreak(net.minecraftforge.event.world.BlockEvent.BreakEvent event) {
        com.hookahmod.block.HookahUpperBlock.checkBaseBreak(event);
    }

    @SubscribeEvent public static void onGrass(net.minecraftforge.event.world.BlockEvent.HarvestDropsEvent event) {
        var state = event.getState();
        var level = event.getWorld();
        if (level.isRemote || event.isSilkTouching()) return;
        if (state.getBlock() == net.minecraft.init.Blocks.TALLGRASS) {
            if (state.getValue(net.minecraft.block.BlockTallGrass.TYPE) != net.minecraft.block.BlockTallGrass.EnumType.GRASS) return;
        } else if (state.getBlock() == net.minecraft.init.Blocks.DOUBLE_PLANT) {
            if (state.getValue(net.minecraft.block.BlockDoublePlant.HALF) != net.minecraft.block.BlockDoublePlant.EnumBlockHalf.LOWER
                    || state.getValue(net.minecraft.block.BlockDoublePlant.VARIANT) != net.minecraft.block.BlockDoublePlant.EnumPlantType.GRASS) return;
        } else return;
        var drops = event.getDrops();
        int before = drops.size();
        if (level.rand.nextFloat() < .08F) drops.add(new net.minecraft.item.ItemStack(ModItems.TOBACCO_SEED.get()));
        if (level.rand.nextFloat() < .05F) drops.add(new net.minecraft.item.ItemStack(ModItems.MINT_SEED.get()));
        if (level.rand.nextFloat() < .05F) drops.add(new net.minecraft.item.ItemStack(ModItems.LAVENDER_SEED.get()));
        com.hookahmod.HookahMod.LOGGER.debug("Harvested grass pos={} extraSeeds={}", event.getPos(), drops.size() - before);
    }
}
