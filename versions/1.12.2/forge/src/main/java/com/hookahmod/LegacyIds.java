package com.hookahmod;

import net.minecraft.util.ResourceLocation;

public final class LegacyIds {
    private LegacyIds() {}

    public static ResourceLocation parse(String key) {
        try {
            return new ResourceLocation(key);
        } catch (IllegalArgumentException error) {
            HookahMod.LOGGER.warn("Discarding invalid item key={} in saved usage", key, error);
            return null;
        }
    }
}
