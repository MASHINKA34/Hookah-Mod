package com.hookahmod.client;

import net.minecraft.client.model.HumanoidModel;

/** The arm callback runs immediately after vanilla computes the held-item pose. */
final class ArmPoses {
    private ArmPoses() {}
    static HumanoidModel.ArmPose inhale() { return HumanoidModel.ArmPose.ITEM; }
}
