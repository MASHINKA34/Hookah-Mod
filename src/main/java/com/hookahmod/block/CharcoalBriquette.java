package com.hookahmod.block;

import com.hookahmod.HookahMod;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

import java.util.List;

/** The placed model, worn model and picking geometry use the same Blockbench poses. */
public record CharcoalBriquette(double baseY, float halfWidth, float height, float halfDepth, Quaternionf rotation) {
    public static final List<CharcoalBriquette> STACK = List.of(
            // The editor's final tilt is around the model X axis, outside the original briquette rotation.
            new CharcoalBriquette(24.902 / 16, .105F, .055F, .080F, new Quaternionf()
                    .rotationX(-5 * Mth.DEG_TO_RAD).rotateY(28 * Mth.DEG_TO_RAD).rotateX(7 * Mth.DEG_TO_RAD)),
            new CharcoalBriquette(25.888 / 16, .090F, .052F, .065F, new Quaternionf()
                    .rotationY(-38 * Mth.DEG_TO_RAD).rotateX(-9 * Mth.DEG_TO_RAD)),
            new CharcoalBriquette(26.576 / 16, .072F, .046F, .060F, new Quaternionf()
                    .rotationY(12 * Mth.DEG_TO_RAD).rotateZ(14 * Mth.DEG_TO_RAD))
    );

    static {
        HookahMod.LOGGER.debug("Loaded hookah charcoal layout pieces={} lowerBaseY={}", STACK.size(), STACK.getFirst().baseY());
    }
}
