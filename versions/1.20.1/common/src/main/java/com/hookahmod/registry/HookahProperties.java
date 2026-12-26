package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import com.hookahmod.item.HookahTier;
import net.minecraft.world.item.Item;

final class HookahProperties {
    private HookahProperties() {}

    static Item.Properties forTier(HookahTier tier) {
        Item.Properties properties = new Item.Properties().stacksTo(1);
        if (tier.fireResistant()) properties.fireResistant();
        HookahMod.LOGGER.debug("Registered hookah properties tier={} armor={}", tier, tier.armor());
        return properties;
    }
}
