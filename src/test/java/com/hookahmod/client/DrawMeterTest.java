package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.config.HookahConfig;
import com.hookahmod.item.HookahMouthpieceItem;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;

import static com.hookahmod.client.DrawMeter.Strength.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DrawMeterTest {
    @Test
    void showsTheReleaseChargeAndRespectsTheMinimumDrawTime() {
        int previous = HookahConfig.minimumChargeTicks;
        try {
            HookahConfig.minimumChargeTicks = 5;
            assertEquals(0f, HookahMouthpieceItem.drawCharge(-1));
            assertEquals(STARTING, at(HookahMouthpieceItem.drawCharge(4)));
            assertEquals(LIGHT, at(HookahMouthpieceItem.drawCharge(5)));
            assertEquals(LIGHT, at(HookahMouthpieceItem.drawCharge(34)));
            assertEquals(MEDIUM, at(HookahMouthpieceItem.drawCharge(35)));
            assertEquals(MEDIUM, at(HookahMouthpieceItem.drawCharge(69)));
            assertEquals(STRONG, at(HookahMouthpieceItem.drawCharge(70)));
            assertEquals(STRONG, at(HookahMouthpieceItem.drawCharge(89)));
            assertEquals(DEEP, at(HookahMouthpieceItem.drawCharge(90)));
            assertEquals(1f, HookahMouthpieceItem.drawCharge(HookahMouthpieceItem.MAX_CHARGE_TICKS + 1));

            HookahConfig.minimumChargeTicks = 80;
            assertEquals(STARTING, at(HookahMouthpieceItem.drawCharge(79)));
            assertEquals(STRONG, at(HookahMouthpieceItem.drawCharge(80)));
        } finally {
            HookahConfig.minimumChargeTicks = previous;
        }
    }

    @Test
    void changesPaletteWithoutRestartingTheWave() {
        assertEquals(24, STARTING.stripY(0));
        assertEquals(204, LIGHT.stripY(5));
        assertEquals(484, MEDIUM.stripY(35));
        assertEquals(624, STRONG.stripY(70));
        assertEquals(704, DEEP.stripY(90));
        assertEquals(820, DEEP.stripY(39));
        for (var strength : values()) {
            assertEquals(strength.stripY(0), strength.stripY(40));
            assertEquals(strength.stripY(20), strength.stripY(100));
        }
    }

    @Test
    void everyAuroraFrameKeepsTheBevelsAndStrengthLinesIntact() throws IOException {
        String path = "/assets/hookahmod/textures/gui/draw_meter.png";
        try (var source = getClass().getResourceAsStream(path)) {
            assertNotNull(source, path);
            var atlas = ImageIO.read(source);
            assertNotNull(atlas, path);
            assertEquals(304, atlas.getWidth());
            assertEquals(2 * DrawMeter.TEXTURE_HEIGHT, atlas.getHeight());

            // Native texels, two per GUI pixel. Compare each strip against the empty track.
            int[] inset = {3, 2, 1, 0, 0, 1, 2, 3};
            int[] lines = {55, 56, 129, 130, 217, 218, 267, 268};
            var frames = new HashSet<Integer>();
            for (var strength : values()) {
                for (int tick = 0; tick < 40; tick++) {
                    int row = 2 * strength.stripY(tick);
                    int[] strip = atlas.getRGB(44, row, 248, 8, null, 0, 248);
                    assertTrue(frames.add(Arrays.hashCode(strip)), "Repeated strip at row " + row);
                    for (int y = 0; y < inset.length; y++) {
                        for (int x = 0; x < inset[y]; x++) {
                            int edge = atlas.getRGB(44 + x, 30 + y);
                            assertEquals(edge, atlas.getRGB(44 + x, row + y));
                            assertEquals(edge, atlas.getRGB(291 - x, row + y));
                        }
                        for (int x : lines) {
                            assertEquals(atlas.getRGB(x, 30 + y), atlas.getRGB(x, row + y));
                        }
                    }
                }
            }
            HookahMod.LOGGER.debug("Verified aurora draw meter texture={} frames={} height={}", path, frames.size(), atlas.getHeight());
        }
    }
}
