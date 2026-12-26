package com.hookahmod.menu;

import com.hookahmod.HookahMod;
import com.hookahmod.block.HookahBlockEntity;
import com.hookahmod.client.HookahScreen;
import com.hookahmod.item.WornHookah;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class LegacyGuiHandler implements IGuiHandler {
    @Override public Object getServerGuiElement(int id, EntityPlayer player, World level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        HookahMod.LOGGER.debug("Opening legacy container id={} player={} pos={} client={}", id, player.getUniqueID(), pos, level.isRemote);
        if (id == 1 && WornHookah.isHookahStack(player.getItemStackFromSlot(EntityEquipmentSlot.CHEST))) {
            return new HookahMenu(player.inventory, player.getUniqueID());
        }
        if (id == 0 && level.isBlockLoaded(pos) && level.getTileEntity(pos) instanceof HookahBlockEntity be
                && be.getInventory().isUsableByPlayer(player)) return new HookahMenu(player.inventory, pos);
        HookahMod.LOGGER.warn("Rejected stale hookah menu id={} player={} pos={}", id, player.getUniqueID(), pos);
        return null;
    }

    @SideOnly(Side.CLIENT)
    @Override public Object getClientGuiElement(int id, EntityPlayer player, World level, int x, int y, int z) {
        if (!(getServerGuiElement(id, player, level, x, y, z) instanceof HookahMenu menu)) return null;
        String key = id == 1 ? player.getItemStackFromSlot(EntityEquipmentSlot.CHEST).getTranslationKey()
                : "item.hookahmod." + menu.getBlockEntity().material().itemId();
        return new HookahScreen(menu, player.inventory, new TextComponentTranslation(key + ".name"));
    }
}
