package com.hookahmod.event;

import com.hookahmod.HookahMod;
import com.hookahmod.PlatformHooks;
import net.minecraft.world.phys.BlockHitResult;
import com.hookahmod.block.HookahLightBlock;
import com.hookahmod.config.HookahConfig;
import com.hookahmod.effect.ModMobEffects;
import com.hookahmod.integration.KingdomsIntegration;
import com.hookahmod.item.HookahBlockItem;
import com.hookahmod.item.WornHookah;
import com.hookahmod.registry.ModBlocks;
import com.hookahmod.smoke.HookahSmoke;
import com.hookahmod.smoking.IntoxicationState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

final class ServerGameplay {

    private static final Map<UUID, GlobalPos> WORN_LIGHTS = new ConcurrentHashMap<>();
    private static final int WORN_LIGHT_INTERVAL = 4;
    // The light is decoration: it only has to reach clients and relight the area.
    // Skipping neighbour and shape updates keeps a walking wearer from poking
    // redstone and observers once per block travelled.
    private static final int LIGHT_UPDATE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final ResourceLocation PALPALYCH_LOCK_ID = HookahMod.id("palpalych_trip_lock");

    private ServerGameplay() {}

    static void tick(MinecraftServer server) {
        ActiveSessions.server().tick();
        HookahSmoke.serverTick(server);
        tickIntoxication(server);
        tickPalPalychTrip(server);
        tickWornHookahLights(server);
    }

    static void release(ServerPlayer player, boolean changingDimension) {
        HookahMod.LOGGER.debug("Releasing player session uuid={} changingDimension={}", player.getUUID(), changingDimension);
        releaseWornHookah(player);
        removeWornHookahLight(player.server, player.getUUID());
        ActiveSessions.server().release(player.getUUID());
        if (changingDimension) IntoxicationState.sync(player);
        endPalPalychTrip(player);
    }

    static void equipment(ServerPlayer player, EquipmentSlot slot, ItemStack equipped) {
        if (slot != EquipmentSlot.CHEST || !WornHookah.isHookahStack(equipped)) return;
        if (KingdomsIntegration.canEquipHookah(player)) return;

        HookahMod.LOGGER.debug("Returning hookah from protected chest slot uuid={}", player.getUUID());
        ItemStack hookah = equipped.copy();
        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        if (!player.getInventory().add(hookah)) {
            player.drop(hookah, false);
        }
        player.displayClientMessage(Component.translatable("message.hookahmod.protected_area"), true);
    }

    private static void tickIntoxication(MinecraftServer server) {
        if (server.getTickCount() % 20 != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            IntoxicationState.decayTick(player);
            IntoxicationState.applyBandEffects(player);
        }
    }

    private static void tickPalPalychTrip(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            boolean tripping = player.hasEffect(ModMobEffects.PALPALYCH_TRIP.get());
            AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
            boolean locked = speed != null && speed.getModifier(PALPALYCH_LOCK_ID) != null;
            if (tripping && !locked) {
                applyTripLock(player);
            } else if (!tripping && locked) {
                clearTripLock(player);
            }
        }
    }

    private static void applyTripLock(ServerPlayer player) {
        PlatformHooks.forcePose(player, Pose.SWIMMING);
        addLockModifier(player.getAttribute(Attributes.MOVEMENT_SPEED));
        addLockModifier(player.getAttribute(Attributes.JUMP_STRENGTH));
    }

    private static void clearTripLock(ServerPlayer player) {
        PlatformHooks.forcePose(player, null);
        removeLockModifier(player.getAttribute(Attributes.MOVEMENT_SPEED));
        removeLockModifier(player.getAttribute(Attributes.JUMP_STRENGTH));
    }

    private static void addLockModifier(AttributeInstance attribute) {
        if (attribute == null || attribute.getModifier(PALPALYCH_LOCK_ID) != null) return;
        attribute.addTransientModifier(new AttributeModifier(PALPALYCH_LOCK_ID, -1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    private static void removeLockModifier(AttributeInstance attribute) {
        if (attribute != null) attribute.removeModifier(PALPALYCH_LOCK_ID);
    }

    private static void endPalPalychTrip(ServerPlayer player) {
        if (player.hasEffect(ModMobEffects.PALPALYCH_TRIP.get())) {
            player.removeEffect(ModMobEffects.PALPALYCH_TRIP.get());
        }
        clearTripLock(player);
    }

    static Item coffeeIngredient() {
        return PlatformHooks.isLoaded("croptopia")
                ? BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "coffee_beans")).orElse(Items.COCOA_BEANS)
                : Items.COCOA_BEANS;
    }

    static InteractionResult placeWorn(Player actor, InteractionHand hand, BlockHitResult hit) {
        if (!(actor instanceof ServerPlayer player) || hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown()
                || !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty()) return InteractionResult.PASS;
        ItemStack stack = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!WornHookah.isHookahStack(stack) || !(stack.getItem() instanceof HookahBlockItem item)) return InteractionResult.PASS;
        var context = new BlockPlaceContext(player, hand, stack.copy(), hit);
        if (!KingdomsIntegration.canMoveHookahBlock(player, context.getClickedPos())) {
            HookahMod.LOGGER.debug("Refused protected hookah placement uuid={} pos={}", player.getUUID(), context.getClickedPos());
            player.displayClientMessage(Component.translatable("message.hookahmod.protected_area"), true);
            return InteractionResult.CONSUME;
        }
        var result = PlatformHooks.place(item, context);
        HookahMod.LOGGER.debug("Placed worn hookah uuid={} pos={} result={}", player.getUUID(), context.getClickedPos(), result);
        if (!result.consumesAction()) return InteractionResult.PASS;
        WornHookah.releaseMouthpiece(player, stack);
        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        return InteractionResult.CONSUME;
    }

    static InteractionResult interact(Player player, InteractionHand hand, net.minecraft.world.entity.Entity target) {
        if (hand != InteractionHand.MAIN_HAND || !(target instanceof Player wearer)) return InteractionResult.PASS;
        ItemStack stack = wearer.getItemBySlot(EquipmentSlot.CHEST);
        if (!WornHookah.isHookahStack(stack)) return InteractionResult.PASS;
        if (player.level().isClientSide) {
            return WornHookah.playerHasMouthpiece(player) || player.getUUID().equals(WornHookah.getActivePlayerUuid(stack))
                    ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        boolean taken = player instanceof ServerPlayer serverPlayer && wearer instanceof ServerPlayer serverWearer
                && WornHookah.tryTakeMouthpiece(serverPlayer, serverWearer, stack);
        HookahMod.LOGGER.debug("Toggled worn hose uuid={} wearer={} changed={}", player.getUUID(), wearer.getUUID(), taken);
        return taken ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    private static void releaseWornHookah(ServerPlayer wearer) {
        ItemStack stack = wearer.getItemBySlot(EquipmentSlot.CHEST);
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
        if (server.getTickCount() % WORN_LIGHT_INTERVAL != 0) return;
        boolean enabled = HookahConfig.wornHookahLight;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (enabled && HookahLightBlock.hasLightSource(player)) {
                updateWornHookahLight(player);
            } else {
                removeWornHookahLight(server, player.getUUID());
            }
        }
    }

    private static void updateWornHookahLight(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        UUID uuid = player.getUUID();
        BlockPos pos = HookahLightBlock.lightPosition(player);
        GlobalPos next = GlobalPos.of(level.dimension(), pos);
        GlobalPos current = WORN_LIGHTS.get(uuid);

        if (current != null && !current.equals(next)) {
            removeWornHookahLight(player.server, uuid);
        }

        BlockState state = level.getBlockState(pos);
        if (state.is(ModBlocks.HOOKAH_LIGHT.get())) {
            WORN_LIGHTS.put(uuid, next);
            return;
        }
        if (next.equals(WORN_LIGHTS.get(uuid))) {
            WORN_LIGHTS.remove(uuid);
        }
        if (!state.isAir()) return;
        if (!level.mayInteract(player, pos) || !KingdomsIntegration.canMoveHookahBlock(player, pos)) return;

        if (level.setBlock(pos, ModBlocks.HOOKAH_LIGHT.get().defaultBlockState(), LIGHT_UPDATE_FLAGS)) {
            WORN_LIGHTS.put(uuid, next);
        }
    }

    private static void removeWornHookahLight(MinecraftServer server, UUID uuid) {
        GlobalPos old = WORN_LIGHTS.remove(uuid);
        if (old == null || WORN_LIGHTS.containsValue(old)) return;
        ServerLevel level = server.getLevel(old.dimension());
        if (level == null || !level.hasChunkAt(old.pos())) return;
        BlockState state = level.getBlockState(old.pos());
        if (state.is(ModBlocks.HOOKAH_LIGHT.get())) {
            level.setBlock(old.pos(), Blocks.AIR.defaultBlockState(), LIGHT_UPDATE_FLAGS);
        }
    }
}
