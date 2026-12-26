package com.hookahmod.network;

import com.hookahmod.ClientBridge;
import com.hookahmod.HookahMod;
import com.hookahmod.trip.TripVisionType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

public record TripEventPayload(TripVisionType visionType, long seed) implements CustomPacketPayload {

    public static final Type<TripEventPayload> TYPE = new Type<>(HookahMod.id("trip_event"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TripEventPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT.map(TripVisionType::byId, TripVisionType::ordinal),
            TripEventPayload::visionType,
            ByteBufCodecs.VAR_LONG,
            TripEventPayload::seed,
            TripEventPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TripEventPayload payload, Player recipient) {
        ClientBridge.triggerTrip(payload.visionType, payload.seed);
    }
}
