package com.hookahmod.client;

import com.hookahmod.config.HookahConfig;
import com.hookahmod.item.HookahMouthpieceItem;
import org.junit.jupiter.api.Test;

import static com.hookahmod.client.DrawMeter.Strength.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
