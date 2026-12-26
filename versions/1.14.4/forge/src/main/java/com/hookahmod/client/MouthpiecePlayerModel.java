package com.hookahmod.client;

import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.util.HandSide;

/** Forge 28 has no custom arm pose event. Adjust the vanilla pose after limb animation. */
final class MouthpiecePlayerModel extends PlayerModel<AbstractClientPlayerEntity> {
    MouthpiecePlayerModel(boolean slim) {
        super(0, slim);
    }

    @Override public void setupAnim(AbstractClientPlayerEntity player, float stride, float amount, float age,
                                    float yaw, float pitch, float scale) {
        super.setupAnim(player, stride, amount, age, yaw, pitch, scale);
        ClientSetup.pose(this, player, HandSide.RIGHT);
        ClientSetup.pose(this, player, HandSide.LEFT);
        rightSleeve.copyFrom(rightArm);
        leftSleeve.copyFrom(leftArm);
    }
}
