package com.hookahmod.client;

import com.hookahmod.block.HookahBlockEntity;
import com.hookahmod.item.HookahMouthpieceItem;
import com.hookahmod.item.WornHookah;
import com.hookahmod.registry.ModItems;
import com.hookahmod.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.audio.ISound;
import net.minecraft.util.SoundCategory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;


import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class HookahSmokingSound extends MovingSound {

    private final EntityPlayer player;

    public HookahSmokingSound(EntityPlayer player) {
        super(ModSounds.SMOKING.get(), SoundCategory.PLAYERS);
        this.player = player;
        this.repeat = true;
        this.repeatDelay = 0;
        this.volume = 0.9F;
        this.pitch = 1.0F;
        this.attenuationType = ISound.AttenuationType.LINEAR;
        updatePosition();
    }

    @Override
    public void update() {
        if (!shouldPlayFor(player)) {
            this.donePlaying = true;
            return;
        }
        updatePosition();
    }

    public void halt() {
            this.donePlaying = true;
    }

    private void updatePosition() {
        HookahBlockEntity be = HookahMouthpieceItem.findClaimedHookah(player, player.world);
        if (be != null) {
            net.minecraft.util.math.Vec3d pos = com.hookahmod.LegacyWorld.center(be.getPos());
            xPosF = (float) (pos.x);
            yPosF = (float) (pos.y);
            zPosF = (float) (pos.z);
            return;
        }

        EntityPlayer wearer = WornHookah.findClaimedWearer(player, player.world);
        if (wearer != null) {
            xPosF = (float) (wearer.posX);
            yPosF = (float) (wearer.posY + wearer.height * 0.72D);
            zPosF = (float) (wearer.posZ);
            return;
        }

        xPosF = (float) (player.posX);
        yPosF = (float) (player.posY + player.getEyeHeight());
        zPosF = (float) (player.posZ);
    }

    public static boolean shouldPlayFor(EntityPlayer player) {
        if (player == null || player.isDead || !player.isEntityAlive() || !player.isHandActive()) return false;
        ItemStack stack = player.getActiveItemStack();
        return stack.getItem().equals(ModItems.HOOKAH_MOUTHPIECE.get());
    }

    /**
     * Every player draws audibly, not just the local one. The used-item slot is
     * already synchronised for remote players, so bystanders can be served from
     * the client without a packet of our own.
     */
    public static void tickLocal() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null) {
            HookahSmokingSoundController.stopAll(mc);
            return;
        }
        HookahSmokingSoundController.tick(mc);
    }
}

final class HookahSmokingSoundController {

    private static final Map<UUID, HookahSmokingSound> ACTIVE = new HashMap<>();

    private HookahSmokingSoundController() {}

    static void tick(Minecraft mc) {
        Iterator<Map.Entry<UUID, HookahSmokingSound>> iterator = ACTIVE.entrySet().iterator();
        while (iterator.hasNext()) {
            HookahSmokingSound sound = iterator.next().getValue();
            if (!sound.isDonePlaying()) continue;
            mc.getSoundHandler().stopSound(sound);
            iterator.remove();
        }

        if (mc.world == null) return;
        for (EntityPlayer player : mc.world.playerEntities) {
            if (!HookahSmokingSound.shouldPlayFor(player)) continue;
            if (ACTIVE.containsKey(player.getUniqueID())) continue;
            HookahSmokingSound sound = new HookahSmokingSound(player);
            ACTIVE.put(player.getUniqueID(), sound);
            mc.getSoundHandler().playSound(sound);
        }
    }

    static void stopAll(Minecraft mc) {
        if (ACTIVE.isEmpty()) return;
        for (HookahSmokingSound sound : ACTIVE.values()) {
            sound.halt();
            mc.getSoundHandler().stopSound(sound);
        }
        ACTIVE.clear();
    }
}
