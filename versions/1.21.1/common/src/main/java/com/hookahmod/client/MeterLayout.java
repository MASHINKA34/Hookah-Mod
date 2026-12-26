package com.hookahmod.client;

import net.minecraft.client.Minecraft;

final class MeterLayout {
    private MeterLayout() {}

    static int occupied(Minecraft mc) {
        if (!mc.gameMode.canHurtPlayer()) return 40;
        var player = mc.player;
        int heartRows = (int) Math.ceil((player.getMaxHealth() + player.getAbsorptionAmount()) / 20.0);
        int armor = player.getArmorValue() > 0 ? 10 : 0;
        int air = player.isUnderWater() || player.getAirSupply() < player.getMaxAirSupply() ? 10 : 0;
        return 51 + Math.max(air, armor + Math.max(0, heartRows - 1) * Math.max(3, 11 - heartRows));
    }

    static void reserve(Minecraft mc, int nextHeight) {
        // This is the final HUD callback. Vanilla has no remaining layers to move.
    }
}
