package com.hookahmod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

import java.util.OptionalInt;

public final class PlatformHooks {
    private PlatformHooks() {}

    public static boolean shouldReleaseOnRemoval(Level level) {
        return !level.isClientSide && !level.restoringBlockSnapshots;
    }

    public static void igniteTnt(Level level, BlockPos pos, net.minecraft.core.Direction side,
                                 ServerPlayer smoker, BlockState state) {
        HookahMod.LOGGER.debug("Igniting TNT player={} pos={} side={}", smoker.getUUID(), pos, side);
        state.onCaughtFire(level, pos, side, smoker);
    }

    public static void forcePose(ServerPlayer player, @Nullable net.minecraft.world.entity.Pose pose) {
        HookahMod.LOGGER.debug("Changing hookah pose uuid={} pose={}", player.getUUID(), pose);
        player.setForcedPose(pose);
    }

    public static net.minecraft.world.InteractionResult place(com.hookahmod.item.HookahBlockItem item,
                                                              net.minecraft.world.item.context.BlockPlaceContext context) {
        return net.neoforged.neoforge.common.CommonHooks.onPlaceItemIntoWorld(context);
    }

    public static com.hookahmod.item.HookahMouthpieceItem mouthpiece(net.minecraft.world.item.Item.Properties properties) {
        return new com.hookahmod.item.HookahMouthpieceItem(properties);
    }

    public static boolean allowBaseBreak(ServerPlayer player, BlockPos pos) {
        var level = player.serverLevel();
        return level.mayInteract(player, pos) && !net.neoforged.neoforge.common.CommonHooks.fireBlockBreak(level,
                player.gameMode.getGameModeForPlayer(), player, pos, level.getBlockState(pos)).isCanceled();
    }

    public static boolean isClient() { return FMLEnvironment.dist == Dist.CLIENT; }

    public static boolean isLoaded(String modId) { return ModList.get().isLoaded(modId); }

    public static boolean cancelPickup(Level level, BlockPos pos, BlockState state, ServerPlayer player) {
        boolean cancelled = NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player)).isCanceled();
        HookahMod.LOGGER.debug("Checked pickup player={} pos={} cancelled={}", player.getUUID(), pos, cancelled);
        return cancelled;
    }

    public static OptionalInt openMenu(ServerPlayer player, MenuProvider provider, @Nullable BlockPos pos) {
        HookahMod.LOGGER.debug("Opening hookah menu player={} pos={} worn={}", player.getUUID(), pos, pos == null);
        return player.openMenu(provider, buf -> {
            buf.writeBoolean(pos == null);
            if (pos != null) buf.writeBlockPos(pos);
        });
    }
}
