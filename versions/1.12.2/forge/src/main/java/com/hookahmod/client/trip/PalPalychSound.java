package com.hookahmod.client.trip;

import com.hookahmod.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.audio.ISound;
import net.minecraft.util.SoundCategory;

public final class PalPalychSound extends MovingSound {

    private final EntityPlayerSP player;

    public PalPalychSound(EntityPlayerSP player) {
        super(ModSounds.PALPALYCH_TRIP.get(), SoundCategory.PLAYERS);
        this.player = player;
        this.repeat = true;
        this.repeatDelay = 0;
        this.volume = 0.75F;
        this.pitch = 1.0F;
        this.attenuationType = ISound.AttenuationType.NONE;
    }

    @Override
    public void update() {
        if (player.isDead || !VideoTripManager.isActive()) {
            this.donePlaying = true;
        }
    }

    public void halt() {
            this.donePlaying = true;
    }
}

final class PalPalychSoundController {

    private static PalPalychSound current;

    private PalPalychSoundController() {}

    static void tick(Minecraft mc, EntityPlayerSP player) {
        if (VideoTripManager.isActive()) {
            if (current == null || current.isDonePlaying()) {
                current = new PalPalychSound(player);
                mc.getSoundHandler().playSound(current);
            }
        } else {
            stop(mc);
        }
    }

    static void stop(Minecraft mc) {
        if (current == null) return;
        current.halt();
        mc.getSoundHandler().stopSound(current);
        current = null;
    }
}
