package com.hookahmod.event;

import com.hookahmod.HookahMod;
import com.hookahmod.PlatformHooks;
import net.minecraft.util.math.RayTraceResult;
import com.hookahmod.block.HookahLightBlock;
import com.hookahmod.config.HookahConfig;
import com.hookahmod.effect.ModMobEffects;
import com.hookahmod.integration.KingdomsIntegration;
import com.hookahmod.item.HookahBlockItem;
import com.hookahmod.item.WornHookah;
import com.hookahmod.registry.ModBlocks;
import com.hookahmod.smoke.HookahSmoke;
import com.hookahmod.smoking.IntoxicationState;
import net.minecraft.util.math.BlockPos;
import com.hookahmod.GlobalPos;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumActionResult;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.init.Items;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.block.state.IBlockState;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

final class ServerGameplay {

    private static final Map<UUID, GlobalPos> WORN_LIGHTS = new ConcurrentHashMap<>();
    private static final int WORN_LIGHT_INTERVAL = 4;
    // The light is decoration: it only has to reach clients and relight the area.
    // Skipping neighbour and shape updates keeps a walking wearer from poking
    // redstone and observers once per block travelled.
    private static final int LIGHT_UPDATE_FLAGS = 2 | 16;
    private static final java.util.UUID PALPALYCH_LOCK_ID = java.util.UUID.fromString("77dc03fb-90b3-405a-84b9-1cc6acd95ce9");

    private ServerGameplay() {}

    static void tick(MinecraftServer server) {
        ActiveSessions.server().tick();
        HookahSmoke.serverTick(server);
        tickIntoxication(server);
        tickPalPalychTrip(server);
        tickWornHookahLights(server);
    }

    static void release(EntityPlayerMP player, boolean changingDimension) {
        HookahMod.LOGGER.debug("Releasing player session uuid={} changingDimension={}", player.getUniqueID(), changingDimension);
        releaseWornHookah(player);
        removeWornHookahLight(player.server, player.getUniqueID());
        ActiveSessions.server().release(player.getUniqueID());
        if (changingDimension) IntoxicationState.sync(player);
        endPalPalychTrip(player);
    }

    static void equipment(EntityPlayerMP player, EntityEquipmentSlot slot, ItemStack equipped) {
        if (slot != EntityEquipmentSlot.CHEST || !WornHookah.isHookahStack(equipped)) return;
        if (KingdomsIntegration.canEquipHookah(player)) return;

        HookahMod.LOGGER.debug("Returning hookah from protected chest slot uuid={}", player.getUniqueID());
        ItemStack hookah = equipped.copy();
        player.setItemStackToSlot(EntityEquipmentSlot.CHEST, ItemStack.EMPTY);
        if (!player.inventory.addItemStackToInventory(hookah)) {
            player.dropItem(hookah, false);
        }
        player.sendStatusMessage(new net.minecraft.util.text.TextComponentTranslation("message.hookahmod.protected_area"), true);
    }

    private static void tickIntoxication(MinecraftServer server) {
        if (server.getTickCounter() % 20 != 0) return;
        for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
            IntoxicationState.decayTick(player);
            IntoxicationState.applyBandEffects(player);
        }
    }

    private static void tickPalPalychTrip(MinecraftServer server) {
        for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
            boolean tripping = player.isPotionActive(ModMobEffects.PALPALYCH_TRIP.get());
            IAttributeInstance speed = player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
            boolean locked = speed != null && speed.getModifier(PALPALYCH_LOCK_ID) != null;
            if (tripping && !locked) {
                applyTripLock(player);
            } else if (tripping && !player.isSneaking()) {
                player.setSneaking(true);
            } else if (!tripping && locked) {
                clearTripLock(player);
            }
        }
    }

    private static void applyTripLock(EntityPlayerMP player) {
        player.setSneaking(true);
        addLockModifier(player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED));
        HookahMod.LOGGER.debug("Applied legacy trip movement lock player={}", player.getUniqueID());
    }

    private static void clearTripLock(EntityPlayerMP player) {
        player.setSneaking(false);
        removeLockModifier(player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED));
        HookahMod.LOGGER.debug("Removed legacy trip movement lock player={}", player.getUniqueID());
    }

    private static void addLockModifier(IAttributeInstance attribute) {
        if (attribute == null || attribute.getModifier(PALPALYCH_LOCK_ID) != null) return;
        attribute.applyModifier(new AttributeModifier(PALPALYCH_LOCK_ID, "Hookah movement lock", -1.0D, 2).setSaved(false));
    }

    private static void removeLockModifier(IAttributeInstance attribute) {
        if (attribute != null) attribute.removeModifier(PALPALYCH_LOCK_ID);
    }

    private static void endPalPalychTrip(EntityPlayerMP player) {
        if (player.isPotionActive(ModMobEffects.PALPALYCH_TRIP.get())) {
            player.removePotionEffect(ModMobEffects.PALPALYCH_TRIP.get());
        }
        clearTripLock(player);
    }

    static ItemStack coffeeIngredient() {
        ResourceLocation coffee = new ResourceLocation("croptopia", "coffee_beans");
        if (PlatformHooks.isLoaded("croptopia") && net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.containsKey(coffee)) {
            return new ItemStack(net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(coffee));
        }
        return new ItemStack(Items.DYE, 1, net.minecraft.item.EnumDyeColor.BROWN.getDyeDamage());
    }

    static EnumActionResult placeWorn(EntityPlayer actor, EnumHand hand, RayTraceResult hit) {
        if (!(actor instanceof EntityPlayerMP player) || hand != EnumHand.MAIN_HAND || !player.isSneaking()
                || !player.getHeldItemMainhand().isEmpty() || !player.getHeldItemOffhand().isEmpty()) return EnumActionResult.PASS;
        ItemStack stack = player.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
        if (!WornHookah.isHookahStack(stack) || !(stack.getItem() instanceof HookahBlockItem item)) return EnumActionResult.PASS;
        var clicked = hit.getBlockPos();
        var block = player.world.getBlockState(clicked).getBlock();
        var target = block.isReplaceable(player.world, clicked) ? clicked : clicked.offset(hit.sideHit);
        if (!player.world.isBlockModifiable(player, target)) return EnumActionResult.FAIL;
        if (!KingdomsIntegration.canMoveHookahBlock(player, target)) {
            HookahMod.LOGGER.debug("Refused protected hookah placement uuid={} pos={}", player.getUniqueID(), target);
            player.sendStatusMessage(new net.minecraft.util.text.TextComponentTranslation("message.hookahmod.protected_area"), true);
            return EnumActionResult.SUCCESS;
        }
        var result = PlatformHooks.place(player, stack, hand, hit);
        HookahMod.LOGGER.debug("Placed worn hookah uuid={} pos={} result={}", player.getUniqueID(), target, result);
        if (!(result == net.minecraft.util.EnumActionResult.SUCCESS)) return EnumActionResult.PASS;
        WornHookah.releaseMouthpiece(player, stack);
        player.setItemStackToSlot(EntityEquipmentSlot.CHEST, ItemStack.EMPTY);
        return EnumActionResult.SUCCESS;
    }

    static EnumActionResult interact(EntityPlayer player, EnumHand hand, net.minecraft.entity.Entity target) {
        if (hand != EnumHand.MAIN_HAND || !(target instanceof EntityPlayer wearer)) return EnumActionResult.PASS;
        ItemStack stack = wearer.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
        if (!WornHookah.isHookahStack(stack)) return EnumActionResult.PASS;
        if (player.world.isRemote) {
            return WornHookah.playerHasMouthpiece(player) || player.getUniqueID().equals(WornHookah.getActivePlayerUuid(stack))
                    ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
        }
        boolean taken = player instanceof EntityPlayerMP serverPlayer && wearer instanceof EntityPlayerMP serverWearer
                && WornHookah.tryTakeMouthpiece(serverPlayer, serverWearer, stack);
        HookahMod.LOGGER.debug("Toggled worn hose uuid={} wearer={} changed={}", player.getUniqueID(), wearer.getUniqueID(), taken);
        return taken ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
    }

    private static void releaseWornHookah(EntityPlayerMP wearer) {
        ItemStack stack = wearer.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
        if (WornHookah.isHookahStack(stack)) WornHookah.releaseMouthpiece(wearer, stack);
    }

    static void stop(MinecraftServer server) {
        HookahMod.LOGGER.info("Closing hookah sessions and removing worn lights count={}", WORN_LIGHTS.size());
        ActiveSessions.server().clear();
        HookahSmoke.clear();
        for (UUID uuid : java.util.List.copyOf(WORN_LIGHTS.keySet())) {
            removeWornHookahLight(server, uuid);
        }
    }

    private static void tickWornHookahLights(MinecraftServer server) {
        if (server.getTickCounter() % WORN_LIGHT_INTERVAL != 0) return;
        boolean enabled = HookahConfig.wornHookahLight;
        for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
            if (enabled && HookahLightBlock.hasLightSource(player)) {
                updateWornHookahLight(player);
            } else {
                removeWornHookahLight(server, player.getUniqueID());
            }
        }
    }

    private static void updateWornHookahLight(EntityPlayerMP player) {
        WorldServer level = player.getServerWorld();
        UUID uuid = player.getUniqueID();
        BlockPos pos = HookahLightBlock.lightPosition(player);
        GlobalPos next = GlobalPos.of(level.provider.getDimensionType(), pos);
        GlobalPos current = WORN_LIGHTS.get(uuid);

        if (current != null && !current.equals(next)) {
            removeWornHookahLight(player.server, uuid);
        }

        IBlockState state = level.getBlockState(pos);
        if (state.getBlock().equals(ModBlocks.HOOKAH_LIGHT.get())) {
            WORN_LIGHTS.put(uuid, next);
            return;
        }
        if (next.equals(WORN_LIGHTS.get(uuid))) {
            WORN_LIGHTS.remove(uuid);
        }
        if (state.getBlock() != Blocks.AIR) return;
        if (!level.isBlockModifiable(player, pos) || !KingdomsIntegration.canMoveHookahBlock(player, pos)) return;

        if (level.setBlockState(pos, ModBlocks.HOOKAH_LIGHT.get().getDefaultState(), LIGHT_UPDATE_FLAGS)) {
            WORN_LIGHTS.put(uuid, next);
        }
    }

    private static void removeWornHookahLight(MinecraftServer server, UUID uuid) {
        GlobalPos old = WORN_LIGHTS.remove(uuid);
        if (old == null || WORN_LIGHTS.containsValue(old)) return;
        WorldServer level = server.getWorld(old.dimension().getId());
        if (level == null || !level.isBlockLoaded(old.pos())) return;
        IBlockState state = level.getBlockState(old.pos());
        if (state.getBlock().equals(ModBlocks.HOOKAH_LIGHT.get())) {
            level.setBlockState(old.pos(), Blocks.AIR.getDefaultState(), LIGHT_UPDATE_FLAGS);
        }
    }
}
