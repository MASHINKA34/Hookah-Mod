package com.hookahmod.network;

import com.hookahmod.HookahMod;
import com.hookahmod.item.WornHookah;
import com.hookahmod.menu.HookahMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;

public record OpenWornHookahPayload() implements CustomPacketPayload {

    public static final Type<OpenWornHookahPayload> TYPE = new Type<>(HookahMod.id("open_worn_hookah"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenWornHookahPayload> STREAM_CODEC =
            StreamCodec.unit(new OpenWornHookahPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(OpenWornHookahPayload payload, Player recipient) {
        if (!(recipient instanceof ServerPlayer player)) return;
        if (!player.isAlive() || player.isSpectator()) return;
        ItemStack stack = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!WornHookah.isHookahStack(stack)) {
            player.displayClientMessage(Component.translatable("message.hookahmod.no_worn_hookah"), true);
            return;
        }
        long start = System.nanoTime();
        var menuId = com.hookahmod.PlatformHooks.openMenu(player, new SimpleMenuProvider(
                (id, inv, p) -> new HookahMenu(id, inv, player.getUUID()),
                stack.getItem().getDescription()
        ), null);
        HookahMod.LOGGER.debug("Worn hookah menu player={} titleKey={} menuId={} durationMs={}",
                player.getUUID(), stack.getDescriptionId(), menuId, (System.nanoTime() - start) / 1_000_000);
    }
}
