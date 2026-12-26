package com.hookahmod.gametest;

import com.hookahmod.HookahMod;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

/** A game-test participant with no external network connection. */
class FakePlayer extends ServerPlayer {
    FakePlayer(ServerLevel level, GameProfile profile) {
        super(level.getServer(), level, profile, ClientInformation.createDefault());
        connection = new ServerGamePacketListenerImpl(level.getServer(), new Connection(PacketFlow.SERVERBOUND),
                this, CommonListenerCookie.createInitial(profile, false));
        HookahMod.LOGGER.debug("Created Forge test player uuid={} dimension={}", getUUID(), level.dimension().location());
    }
}
