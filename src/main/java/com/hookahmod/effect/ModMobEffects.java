package com.hookahmod.effect;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ContentRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;

import java.util.function.Supplier;

public final class ModMobEffects {
    public static final ContentRegistry<MobEffect> MOB_EFFECTS = new ContentRegistry<>(Registries.MOB_EFFECT);

    public static final Supplier<Holder<MobEffect>> SEA_LUCK = effect("sea_luck", SeaLuckEffect::new);
    public static final Supplier<Holder<MobEffect>> HASHISH_TRIP = effect("hashish_trip", HashishTripEffect::new);
    public static final Supplier<Holder<MobEffect>> PALPALYCH_TRIP = effect("palpalych_trip", PalPalychTripEffect::new);
    public static final Supplier<Holder<MobEffect>> ABYSS_TRIP = effect("abyss_trip", AbyssTripEffect::new);

    private static Supplier<Holder<MobEffect>> effect(String id, Supplier<MobEffect> factory) {
        var registered = MOB_EFFECTS.register(id, factory);
        HookahMod.LOGGER.debug("Queued hookah effect id={}", id);
        return () -> BuiltInRegistries.MOB_EFFECT.wrapAsHolder(registered.get());
    }

    private ModMobEffects() {}
}
