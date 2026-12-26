package com.hookahmod.client;

import net.minecraft.client.Minecraft;

final class MeterLayout {
    private MeterLayout() {}

    static int occupied(Minecraft mc) {
        return Math.max(mc.gui.leftHeight, mc.gui.rightHeight);
    }

    static void reserve(Minecraft mc, int nextHeight) {
        mc.gui.leftHeight = Math.max(mc.gui.leftHeight, nextHeight);
        mc.gui.rightHeight = Math.max(mc.gui.rightHeight, nextHeight);
    }
}
