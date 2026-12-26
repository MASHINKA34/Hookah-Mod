package com.hookahmod;

import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.block.state.IBlockState;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent;
import javax.annotation.Nullable;

import java.util.OptionalInt;

public final class PlatformHooks {
    private PlatformHooks() {}

    public static boolean shouldReleaseOnRemoval(World level) {
        return !level.isRemote && !level.restoringBlockSnapshots;
    }

    public static void igniteTnt(World level, BlockPos pos, net.minecraft.util.EnumFacing side,
                                 EntityPlayerMP smoker, IBlockState state) {
        HookahMod.LOGGER.debug("Igniting TNT player={} pos={} side={}", smoker.getUniqueID(), pos, side);
        if (state.getBlock() instanceof net.minecraft.block.BlockTNT tnt) {
            tnt.explode(level, pos, state.withProperty(net.minecraft.block.BlockTNT.EXPLODE, true), smoker);
        }
    }

    public static net.minecraft.util.EnumActionResult place(EntityPlayerMP player, net.minecraft.item.ItemStack stack,
                                                           net.minecraft.util.EnumHand hand, net.minecraft.util.math.RayTraceResult hit) {
        var pos = hit.getBlockPos();
        var previous = player.getHeldItem(hand);
        var copy = stack.copy();
        player.setHeldItem(hand, copy);
        try {
            return net.minecraftforge.common.ForgeHooks.onPlaceItemIntoWorld(copy, player, player.world, pos, hit.sideHit,
                    (float) (hit.hitVec.x - pos.getX()), (float) (hit.hitVec.y - pos.getY()), (float) (hit.hitVec.z - pos.getZ()), hand);
        } catch (RuntimeException error) {
            HookahMod.LOGGER.error("Worn hookah placement failed player={} pos={} hand={}", player.getUniqueID(), pos, hand, error);
            throw error;
        } finally {
            player.setHeldItem(hand, previous);
        }
    }

    public static com.hookahmod.item.HookahMouthpieceItem mouthpiece(com.hookahmod.item.LegacyItem.Properties properties) {
        return new com.hookahmod.item.HookahMouthpieceItem(properties);
    }

    public static boolean allowBaseBreak(EntityPlayerMP player, BlockPos pos) {
        var level = player.world;
        return level.isBlockModifiable(player, pos) && net.minecraftforge.common.ForgeHooks.onBlockBreakEvent(level,
                player.interactionManager.getGameType(), player, pos) >= 0;
    }

    public static boolean isClient() { return net.minecraftforge.fml.common.FMLCommonHandler.instance().getSide() == Side.CLIENT; }

    public static boolean isLoaded(String modId) { return net.minecraftforge.fml.common.Loader.isModLoaded(modId); }

    public static boolean cancelPickup(World level, BlockPos pos, IBlockState state, EntityPlayerMP player) {
        boolean cancelled = MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player));
        HookahMod.LOGGER.debug("Checked pickup player={} pos={} cancelled={}", player.getUniqueID(), pos, cancelled);
        return cancelled;
    }

    public static OptionalInt openMenu(EntityPlayerMP player, @Nullable BlockPos pos) {
        HookahMod.LOGGER.debug("Opening hookah menu player={} pos={} worn={}", player.getUniqueID(), pos, pos == null);
        var previous = player.openContainer;
        BlockPos at = pos == null ? BlockPos.ORIGIN : pos;
        if (pos == null) {
            // FML constructs the screen synchronously from the client's chest slot.
            // Send same-tick equipment changes before switching to the new window.
            player.inventoryContainer.detectAndSendChanges();
            HookahMod.LOGGER.debug("Synchronized armor before opening worn hookah player={}", player.getUniqueID());
        }
        player.openGui(HookahMod.INSTANCE, pos == null ? 1 : 0, player.world, at.getX(), at.getY(), at.getZ());
        return player.openContainer == previous ? OptionalInt.empty() : OptionalInt.of(player.openContainer.windowId);
    }
}
