package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;

import java.util.function.Supplier;

public final class ModSounds {

    public static final ContentRegistry<SoundEvent> SOUNDS =
            new ContentRegistry<>(Registries.SOUND_EVENT);

    public static final Supplier<SoundEvent> SMOKING =
            SOUNDS.register("smoking", () -> SoundEvent.createVariableRangeEvent(HookahMod.id("smoking")));

    public static final Supplier<SoundEvent> HASHISH_TRIP_MUSIC =
            SOUNDS.register("hashish_trip_music", () -> SoundEvent.createVariableRangeEvent(HookahMod.id("hashish_trip_music")));

    public static final Supplier<SoundEvent> PALPALYCH_TRIP =
            SOUNDS.register("palpalych_trip", () -> SoundEvent.createVariableRangeEvent(HookahMod.id("palpalych_trip")));

    public static final Supplier<SoundEvent> WHITE_MONSTER_BURP =
            SOUNDS.register("white_monster_burp", () -> SoundEvent.createVariableRangeEvent(HookahMod.id("white_monster_burp")));

    private ModSounds() {}
}
