package com.hookahmod.client;

import net.minecraft.client.model.HumanoidModel;

/** Fabric's arm callback runs immediately after vanilla computes the held-item pose. */
final class ArmPoses {
    private ArmPoses() {}
    static HumanoidModel.ArmPose inhale() { return HumanoidModel.ArmPose.ITEM; }
}
