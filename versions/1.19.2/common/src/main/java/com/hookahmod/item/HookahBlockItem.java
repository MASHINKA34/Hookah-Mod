package com.hookahmod.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.hookahmod.HookahMod;
import com.hookahmod.integration.KingdomsIntegration;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class HookahBlockItem extends BlockItem implements TieredHookahItem {

    private final HookahTier tier;
    private final Multimap<Attribute, AttributeModifier> armor;

    public HookahBlockItem(Block block, Properties properties) {
        this(block, properties, HookahTier.NORMAL);
    }

    public HookahBlockItem(Block block, Properties properties, HookahTier tier) {
        super(block, properties);
        this.tier = tier;
        armor = tier == HookahTier.NORMAL ? ImmutableMultimap.of() :
                ImmutableMultimap.of(Attributes.ARMOR, new AttributeModifier(
                        UUID.fromString("dccbc75e-44cd-45cd-8ca0-cf9b5b54ca83"), "Hookah chest armor",
                        tier.armor(), AttributeModifier.Operation.ADDITION));
        HookahMod.LOGGER.debug("Created wearable hookah tier={} armor={}", tier, tier.armor());
    }

    @Override public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.CHEST ? armor : super.getDefaultAttributeModifiers(slot);
    }

    @Override
    public HookahTier tier() {
        return tier;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slotId, boolean selected) {
        if (!level.isClientSide) WornHookah.clearStaleSession(stack);
    }

    @Override
    public String getDescriptionId() {
        return "item.hookahmod." + tier.itemId();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer
                && !KingdomsIntegration.canEquipHookah(serverPlayer)) {
            HookahMod.LOGGER.debug("Hookah equip denied player={} tier={}", player.getUUID(), tier);
            player.displayClientMessage(Component.translatable("message.hookahmod.protected_area"), true);
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        var held = player.getItemInHand(hand);
        var previous = player.getItemBySlot(EquipmentSlot.CHEST);
        if (held.getCount() != 1 || EnchantmentHelper.hasBindingCurse(previous) || ItemStack.matches(held, previous)) {
            HookahMod.LOGGER.debug("Cannot swap chest slot player={} held={} worn={}", player.getUUID(), held, previous);
            return InteractionResultHolder.fail(held);
        }
        if (!level.isClientSide) player.awardStat(Stats.ITEM_USED.get(this));
        var replaced = previous.copy();
        player.setItemSlot(EquipmentSlot.CHEST, held.split(1));
        var result = InteractionResultHolder.sidedSuccess(replaced, level.isClientSide);
        HookahMod.LOGGER.debug("Swapped worn hookah player={} tier={} result={}", player.getUUID(), tier, result.getResult());
        return result;
    }
}
