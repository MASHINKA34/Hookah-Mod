package com.hookahmod.block;

import com.hookahmod.item.WornHookah;
import net.minecraft.util.math.BlockPos;
import java.util.Random;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.block.BlockAir;
import net.minecraft.block.state.IBlockState;

public final class HookahLightBlock extends BlockAir {
    public static final int LIGHT_LEVEL = 8;
    public static final int CHECK_INTERVAL = 20;

    public HookahLightBlock() {
        setLightLevel(LIGHT_LEVEL / 15.0F);
        com.hookahmod.HookahMod.LOGGER.debug("Registered wearable light brightness={}", LIGHT_LEVEL);
    }

    public static BlockPos lightPosition(EntityPlayer player) {
        return new BlockPos(player.posX, player.posY + player.height * 0.72D, player.posZ);
    }

    public static boolean hasLightSource(EntityPlayer player) {
        ItemStack stack = player.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
        return player.isEntityAlive() && !player.isSpectator() && WornHookah.isHookahStack(stack) && WornHookah.hasCoal(stack);
    }

    @Override
    public void onBlockAdded(World level, BlockPos pos, IBlockState state) {
        if (!level.isRemote) level.scheduleUpdate(pos, this, CHECK_INTERVAL);
    }

    @Override
    public void updateTick(World level, BlockPos pos, IBlockState state, Random random) {
        for (EntityPlayer player : level.playerEntities) {
            if (hasLightSource(player) && pos.equals(lightPosition(player))) {
                level.scheduleUpdate(pos, this, CHECK_INTERVAL);
                return;
            }
        }
        level.setBlockToAir(pos);
    }
}
