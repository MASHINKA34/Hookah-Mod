package com.hookahmod.client;

import net.minecraft.client.model.ModelPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumHandSide;

final class MouthpiecePlayerModel extends ModelPlayer {
    MouthpiecePlayerModel(boolean slim) { super(0, slim); }

    @Override public void setRotationAngles(float stride, float amount, float age, float yaw, float pitch, float scale, Entity player) {
        super.setRotationAngles(stride, amount, age, yaw, pitch, scale, player);
        if (player instanceof EntityLivingBase living) {
            ClientSetup.pose(this, living, EnumHandSide.RIGHT);
            ClientSetup.pose(this, living, EnumHandSide.LEFT);
            copyModelAngles(bipedRightArm, bipedRightArmwear);
            copyModelAngles(bipedLeftArm, bipedLeftArmwear);
        }
    }
}
