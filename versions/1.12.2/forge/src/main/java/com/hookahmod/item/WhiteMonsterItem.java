package com.hookahmod.item;

import com.hookahmod.registry.ModSounds;
import com.hookahmod.registry.SmokeColor;
import com.hookahmod.registry.ModItems;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

import net.minecraft.item.EnumAction;
import net.minecraft.world.World;
import net.minecraft.block.Block;


public class WhiteMonsterItem extends com.hookahmod.item.LegacyItem.Placed {

    public WhiteMonsterItem(Block block, com.hookahmod.item.LegacyItem.Properties properties) {
        super(block, properties);
    }

    @Override
    public String getTranslationKey() {
        return "item.hookahmod.white_monster";
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World level, EntityPlayer player, EnumHand hand) {
        player.setActiveHand(hand); return new ActionResult<>(net.minecraft.util.EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.DRINK;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack stack, World level, EntityLivingBase entity) {
        ItemStack result = stack;
        if (entity instanceof EntityPlayer player && !player.capabilities.isCreativeMode) {
            stack.shrink(1);
            ItemStack emptyCan = new ItemStack(ModItems.EMPTY_WHITE_MONSTER.get());
            if (stack.isEmpty()) {
                result = emptyCan;
            } else if (!player.inventory.addItemStackToInventory(emptyCan)) {
                player.dropItem(emptyCan, false);
            }
        }
        if (level instanceof WorldServer server && entity instanceof EntityPlayerMP player) {
            player.addPotionEffect(new PotionEffect(MobEffects.SPEED, 30 * 20, 0));
            net.minecraft.util.math.Vec3d look = player.getLookVec();
            net.minecraft.util.math.Vec3d mouth = player.getPositionEyes(1.0F).add(look.scale(0.35D)).add(0.0D, -0.18D, 0.0D);
            server.playSound(null, mouth.x, mouth.y, mouth.z,
                    ModSounds.WHITE_MONSTER_BURP.get(), SoundCategory.PLAYERS, 1.0F, 1.0F);
            net.minecraft.util.math.Vec3d referenceUp = Math.abs(look.y) > 0.95D ? new net.minecraft.util.math.Vec3d(1.0D, 0.0D, 0.0D) : new net.minecraft.util.math.Vec3d(0.0D, 1.0D, 0.0D);
            net.minecraft.util.math.Vec3d right = look.crossProduct(referenceUp).normalize();
            net.minecraft.util.math.Vec3d coneUp = right.crossProduct(look).normalize();
            for (int i = 0; i < 64; i++) {
                double radius = Math.sqrt(player.getRNG().nextDouble()) * 0.32D;
                double angle = player.getRNG().nextDouble() * Math.PI * 2.0D;
                net.minecraft.util.math.Vec3d direction = look
                        .add(right.scale(Math.cos(angle) * radius))
                        .add(coneUp.scale(Math.sin(angle) * radius))
                        .normalize();
                double speed = 0.035D + player.getRNG().nextDouble() * 0.045D;
                SmokeColor.BUBBLE.send(server,
                        mouth.x,
                        mouth.y,
                        mouth.z,
                        0,
                        direction.x * speed,
                        direction.y * speed + 0.006D,
                        direction.z * speed,
                        1.0D, null
                );
            }
        }
        return result;
    }

    public static void giveEmptyCan(EntityPlayer player) {
        ItemStack emptyCan = new ItemStack(ModItems.EMPTY_WHITE_MONSTER.get());
        if (!player.inventory.addItemStackToInventory(emptyCan)) {
            player.dropItem(emptyCan, false);
        }
    }
}
