package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import com.hookahmod.item.HookahTier;
import net.minecraft.world.item.Item;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Unbreakable;

final class HookahProperties {
    private HookahProperties() {}

    static Item.Properties forTier(HookahTier tier) {
        Item.Properties properties = new Item.Properties()
                .stacksTo(1)
                .component(DataComponents.UNBREAKABLE, new Unbreakable(false))
                .attributes(ItemAttributeModifiers.builder()
                        .add(
                                Attributes.ARMOR,
                                new AttributeModifier(
                                        HookahMod.id("hookah_" + tier.getSerializedName() + "_armor"),
                                        tier.armor(),
                                        AttributeModifier.Operation.ADD_VALUE
                                ),
                                EquipmentSlotGroup.CHEST
                        )
                        .build());
        if (tier.fireResistant()) properties.component(DataComponents.FIRE_RESISTANT, Unit.INSTANCE);
        HookahMod.LOGGER.debug("Registered hookah properties tier={} armor={}", tier, tier.armor());
        return properties;
    }
}
