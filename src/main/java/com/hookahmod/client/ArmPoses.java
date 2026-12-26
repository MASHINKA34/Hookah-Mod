package com.hookahmod.client;

import net.minecraft.client.model.HumanoidModel;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

public final class ArmPoses {
    private ArmPoses() {}

    public static final EnumProxy<HumanoidModel.ArmPose> INHALE = new EnumProxy<>(HumanoidModel.ArmPose.class,
            false, (IArmPoseTransformer) MouthpieceDrawPose::poseArm);

    static HumanoidModel.ArmPose inhale() { return INHALE.getValue(); }
}
