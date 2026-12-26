package com.hookahmod.network;

import com.hookahmod.HookahMod;
import com.hookahmod.item.WornHookah;

import com.hookahmod.network.PacketCodec;
import com.hookahmod.network.HookahPayload;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.EntityPlayer;

public record OpenWornHookahPayload() implements HookahPayload {

    public static final Type<OpenWornHookahPayload> TYPE = new Type<>(HookahMod.id("open_worn_hookah"));
    public static final PacketCodec<OpenWornHookahPayload> STREAM_CODEC =
            PacketCodec.unit(new OpenWornHookahPayload());

    @Override
    public Type<? extends HookahPayload> type() { return TYPE; }

    public static void handle(OpenWornHookahPayload payload, EntityPlayer recipient) {
        if (!(recipient instanceof EntityPlayerMP player)) return;
        if (!player.isEntityAlive() || player.isSpectator()) return;
        ItemStack stack = player.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
        if (!WornHookah.isHookahStack(stack)) {
            player.sendStatusMessage(new net.minecraft.util.text.TextComponentTranslation("message.hookahmod.no_worn_hookah"), true);
            return;
        }
        long start = System.nanoTime();
        var menuId = com.hookahmod.PlatformHooks.openMenu(player, null);
        HookahMod.LOGGER.debug("Worn hookah menu player={} titleKey={} menuId={} durationMs={}",
                player.getUniqueID(), stack.getTranslationKey(), menuId, (System.nanoTime() - start) / 1_000_000);
    }
}
