package com.hookahmod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;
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
        return net.minecraftforge.common.ForgeHooks.onPlaceItemIntoWorld(context);
    }

    public static com.hookahmod.item.HookahMouthpieceItem mouthpiece(net.minecraft.world.item.Item.Properties properties) {
        return new com.hookahmod.client.ForgeMouthpieceItem(properties);
    }

    public static boolean allowBaseBreak(ServerPlayer player, BlockPos pos) {
        var level = player.serverLevel();
        return level.mayInteract(player, pos) && net.minecraftforge.common.ForgeHooks.onBlockBreakEvent(level,
                player.gameMode.getGameModeForPlayer(), player, pos) >= 0;
    }

    public static boolean isClient() { return FMLEnvironment.dist == Dist.CLIENT; }

    public static boolean isLoaded(String modId) { return ModList.get().isLoaded(modId); }

    public static boolean cancelPickup(Level level, BlockPos pos, BlockState state, ServerPlayer player) {
        boolean cancelled = MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player));
        HookahMod.LOGGER.debug("Checked pickup player={} pos={} cancelled={}", player.getUUID(), pos, cancelled);
        return cancelled;
    }

    public static OptionalInt openMenu(ServerPlayer player, MenuProvider provider, @Nullable BlockPos pos) {
        HookahMod.LOGGER.debug("Opening hookah menu player={} pos={} worn={}", player.getUUID(), pos, pos == null);
        var previous = player.containerMenu;
        player.openMenu(provider, buf -> {
            buf.writeBoolean(pos == null);
            if (pos != null) buf.writeBlockPos(pos);
        });
        return player.containerMenu == previous ? OptionalInt.empty() : OptionalInt.of(player.containerMenu.containerId);
    }
}
