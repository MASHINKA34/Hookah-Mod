package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.config.HookahConfig;
import com.hookahmod.item.HookahMouthpieceItem;
import com.hookahmod.smoking.MouthpiecePosition;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

final class DrawMeter {
    static final ResourceLocation LAYER = HookahMod.id("draw_meter");
    private static final ResourceLocation TEXTURE = HookahMod.id("textures/gui/draw_meter.png");
    // UV coordinates are in GUI pixels. The Aseprite artwork uses two texels per GUI pixel.
    private static final int WIDTH = 152;
    private static final int HEIGHT = 23;
    private static final int TRACK_X = 22;
    private static final int TRACK_Y = 15;
    private static final int TRACK_WIDTH = 124;
    private static final int TRACK_HEIGHT = 4;
    // The full charge strip sits one pixel below the panel in the texture.
    private static final int STRIP_Y = HEIGHT + 1;
    private static final int TEXTURE_HEIGHT = STRIP_Y + TRACK_HEIGHT;

    private DrawMeter() {}

    static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        var player = mc.player;
        if (mc.options.hideGui || mc.screen != null || mc.gameMode == null || player == null
                || !player.isAlive() || player.isSpectator() || !MouthpiecePosition.isDrawing(player)) return;

        float charge = HookahMouthpieceItem.drawCharge(player.getTicksUsingItem());
        Strength strength = Strength.at(charge);
        int x = (graphics.guiWidth() - WIDTH) / 2;
        int occupied = Math.max(mc.gui.leftHeight, mc.gui.rightHeight);
        // The height counters point to the top of the next vanilla status row.
        int y = Math.max(0, graphics.guiHeight() - occupied + 6 - HEIGHT);
        graphics.blit(TEXTURE, x, y, 0, 0, WIDTH, HEIGHT, WIDTH, TEXTURE_HEIGHT);
        int filled = Math.round(TRACK_WIDTH * charge);
        if (filled > 0) {
            graphics.blit(TEXTURE, x + TRACK_X, y + TRACK_Y, TRACK_X, STRIP_Y, filled, TRACK_HEIGHT, WIDTH, TEXTURE_HEIGHT);
        }

        String percent = Math.round(charge * 100) + "%";
        graphics.drawString(mc.font, strength.label, x + TRACK_X, y + 4, 0xFFF0E2CA, false);
        graphics.drawString(mc.font, percent, x + TRACK_X + TRACK_WIDTH - mc.font.width(percent),
                y + 4, strength.color, false);

        // Leave room above the meter for the item name and action bar. Vanilla lowers the name in Creative.
        int nextHeight = graphics.guiHeight() - y + mc.font.lineHeight + 2 + (mc.gameMode.canHurtPlayer() ? 0 : 14);
        mc.gui.leftHeight = Math.max(mc.gui.leftHeight, nextHeight);
        mc.gui.rightHeight = Math.max(mc.gui.rightHeight, nextHeight);
    }

    enum Strength {
        STARTING("starting", 0xFFC6BCC4),
        LIGHT("light", 0xFFA2D8DB),
        MEDIUM("medium", 0xFFE3D8AE),
        STRONG("strong", 0xFFFFD497),
        DEEP("deep", 0xFFFFAB82);

        final Component label;
        final int color;

        Strength(String key, int color) {
            this.label = Component.translatable("hud.hookahmod.draw." + key);
            this.color = color;
        }

        static Strength at(float charge) {
            if (charge < HookahMouthpieceItem.drawCharge(HookahConfig.minimumChargeTicks)) return STARTING;
            if (charge < 0.35f) return LIGHT;
            if (charge < 0.70f) return MEDIUM;
            if (charge < 0.90f) return STRONG;
            return DEEP;
        }
    }
}
