package com.hookahmod.client;

import net.minecraft.client.model.HumanoidModel;

/** Forge expands the arm pose enum through its factory. */
final class ArmPoses {
    private ArmPoses() {}

    static final HumanoidModel.ArmPose INHALE = HumanoidModel.ArmPose.create(
            "HOOKAHMOD_INHALE", false, MouthpieceDrawPose::poseArm);

    static HumanoidModel.ArmPose inhale() { return INHALE; }
}
