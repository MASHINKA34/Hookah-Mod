package com.hookahmod.event;

import com.hookahmod.HookahMod;
import com.hookahmod.PlatformHooks;
import com.hookahmod.block.HookahBlockEntity;
import com.hookahmod.registry.ModBlocks;
import com.hookahmod.smoking.IntoxicationState;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

import java.util.HashSet;
import java.util.List;

public final class ServerEvents {
    private ServerEvents() {}

    public static Item coffeeIngredient() { return ServerGameplay.coffeeIngredient(); }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(ServerGameplay::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(ServerGameplay::stop);
        ServerPlayerEvents.JOIN.register(IntoxicationState::sync);
        ServerPlayerEvents.AFTER_RESPAWN.register((old, player, alive) -> IntoxicationState.sync(player));
        ServerPlayerEvents.LEAVE.register(player -> ServerGameplay.release(player, false));
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, cause) -> {
            if (entity instanceof ServerPlayer player) ServerGameplay.release(player, false);
        });
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, before, after) ->
                ServerGameplay.release(player, true));
        ServerEntityEvents.EQUIPMENT_CHANGE.register((entity, slot, before, after) -> {
            if (entity instanceof ServerPlayer player) ServerGameplay.equipment(player, slot, after);
        });
        // During runPostLoad, looking up the block above would wait on the same unfinished chunk.
        var repairs = new HashSet<HookahBlockEntity>();
        ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((be, level) -> {
            if (be instanceof HookahBlockEntity hookah) repairs.add(hookah);
        });
        ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((be, level) -> {
            if (be instanceof HookahBlockEntity hookah) repairs.remove(hookah);
        });
        ServerTickEvents.START_SERVER_TICK.register(server -> {
            if (repairs.isEmpty()) return;
            var ready = List.copyOf(repairs);
            repairs.clear();
            HookahMod.LOGGER.debug("Checking upper hookah blocks after load count={}", ready.size());
            for (var hookah : ready) {
                if (!hookah.isRemoved()) hookah.repairUpper();
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> repairs.clear());
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> ServerGameplay.placeWorn(player, hand, hit));
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> ServerGameplay.interact(player, hand, entity));
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, be) -> {
            if (!state.is(ModBlocks.HOOKAH_UPPER.get()) || !(player instanceof ServerPlayer serverPlayer)) return true;
            var base = pos.below();
            return !level.getBlockState(base).is(ModBlocks.HOOKAH.get()) || PlatformHooks.allowBaseBreak(serverPlayer, base);
        });
        HookahMod.LOGGER.info("Registered Fabric server lifecycle, interactions and equipment listeners");
    }
}
