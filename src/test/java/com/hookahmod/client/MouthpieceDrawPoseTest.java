package com.hookahmod.client;

import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MouthpieceDrawPoseTest {
    @Test
    void releasingAndPressingAgainReverseTheMovementFromTheCurrentPose() {
        var motion = new MouthpieceDrawPose.Motion(InteractionHand.OFF_HAND);
        for (int tick = 0; tick < 3; tick++) motion.advance(true);
        float beforeRelease = motion.amount(1);
        motion.advance(false);
        assertEquals(beforeRelease, motion.amount(0));
        float beforePress = motion.amount(1);
        assertTrue(beforePress > 0 && beforePress < beforeRelease);

        motion.advance(true);
        assertEquals(beforePress, motion.amount(0));
        assertTrue(motion.amount(1) > beforePress);
        for (int tick = 0; tick < 20; tick++) motion.advance(true);
        assertEquals(1f, motion.amount(.5f));
        for (int tick = 0; tick < 6; tick++) motion.advance(false);
        assertEquals(0f, motion.amount(1), 0.00001f);
    }

    @Test
    void biteReachesTheRotatedFaceWithEitherHandOnBothPlayerModels() {
        for (int side : new int[]{-1, 1}) {
            for (boolean slim : new boolean[]{true, false}) {
                for (boolean crouch : new boolean[]{true, false}) {
                    for (int yaw : new int[]{-78, -30, 0, 30, 78}) {
                        for (int pitch : new int[]{-65, 0, 35, 75}) {
                            checkContact(side, slim, crouch, yaw * Mth.DEG_TO_RAD, pitch * Mth.DEG_TO_RAD);
                        }
                    }
                }
            }
        }
    }

    private static void checkContact(int side, boolean slim, boolean crouch, float yaw, float pitch) {
        var target = MouthpieceDrawPose.grip(side, slim, crouch, yaw, pitch);
        // Recreate the vanilla item-in-hand layer and the bent tip from the GeckoLib model, in pixels.
        var tip = new Vector3f(0, .25f, 2.78f).add(new Vector3f(0, 0, 6.91f - 2.78f).rotateX(-8 * Mth.DEG_TO_RAD));
        tip.mul(1 + target.slide() / tip.length());
        target.wrist().transform(tip);
        tip.add(side, 2.16f, -10).rotateY(Mth.PI).rotateX(-Mth.HALF_PI);
        target.arm().transform(tip).add(-side * (slim ? 4.5f : 5f), crouch ? 5.2f : 2f, 0);
        Vector3f lips = new Quaternionf().rotationYXZ(yaw, pitch, 0)
                .transform(new Vector3f(-side * .4f, -1.75f, -4.25f)).add(0, crouch ? 4.2f : 0, 0);
        assertTrue(tip.distance(lips) < .01f, () -> "Bite missed lips: side=" + side + " slim=" + slim
                + " crouch=" + crouch + " yaw=" + yaw + " pitch=" + pitch + " gap=" + tip.distance(lips));
    }
}
