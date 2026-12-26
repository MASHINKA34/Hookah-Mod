package com.hookahmod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.Nullable;


import java.util.OptionalInt;

public final class PlatformHooks {
    private PlatformHooks() {}

    public static boolean shouldReleaseOnRemoval(Level level) {
        return !level.isClientSide;
    }

    public static void igniteTnt(Level level, BlockPos pos, net.minecraft.core.Direction side,
                                 ServerPlayer smoker, BlockState state) {
        HookahMod.LOGGER.debug("Igniting TNT player={} pos={} side={}", smoker.getUUID(), pos, side);
        net.minecraft.world.level.block.TntBlock.explode(level, pos, smoker);
    }

    public static void forcePose(ServerPlayer player, @Nullable net.minecraft.world.entity.Pose pose) {
        HookahMod.LOGGER.debug("Changing hookah pose uuid={} pose={}", player.getUUID(), pose);
        if (pose != null) player.setPose(pose);
    }

    public static net.minecraft.world.InteractionResult place(com.hookahmod.item.HookahBlockItem item,
                                                              net.minecraft.world.item.context.BlockPlaceContext context) {
        return item.place(context);
    }

    public static com.hookahmod.item.HookahMouthpieceItem mouthpiece(net.minecraft.world.item.Item.Properties properties) {
        return new com.hookahmod.item.HookahMouthpieceItem(properties);
    }

    public static boolean allowBaseBreak(ServerPlayer player, BlockPos pos) {
        var level = player.serverLevel();
        return level.mayInteract(player, pos) && !cancelPickup(level, pos, level.getBlockState(pos), player);
    }

    public static boolean isClient() { return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT; }

    public static boolean isLoaded(String modId) { return FabricLoader.getInstance().isModLoaded(modId); }

    public static boolean cancelPickup(Level level, BlockPos pos, BlockState state, ServerPlayer player) {
        boolean cancelled = !PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level, player, pos, state, level.getBlockEntity(pos));
        HookahMod.LOGGER.debug("Checked pickup player={} pos={} cancelled={}", player.getUUID(), pos, cancelled);
        return cancelled;
    }

    public static OptionalInt openMenu(ServerPlayer player, MenuProvider provider, @Nullable BlockPos pos) {
        HookahMod.LOGGER.debug("Opening hookah menu player={} pos={} worn={}", player.getUUID(), pos, pos == null);
        return player.openMenu(new ExtendedScreenHandlerFactory() {
            @Override public void writeScreenOpeningData(ServerPlayer viewer, net.minecraft.network.FriendlyByteBuf buf) {
                buf.writeBoolean(pos != null);
                if (pos != null) buf.writeBlockPos(pos);
                HookahMod.LOGGER.debug("Sent hookah menu player={} pos={}", viewer.getUUID(), pos);
            }
            @Override public Component getDisplayName() { return provider.getDisplayName(); }
            @Override public AbstractContainerMenu createMenu(int windowId, Inventory inv, Player viewer) {
                return provider.createMenu(windowId, inv, viewer);
            }
        });
    }
}
