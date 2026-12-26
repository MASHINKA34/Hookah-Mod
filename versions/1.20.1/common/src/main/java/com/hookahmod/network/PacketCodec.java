package com.hookahmod.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Buffer codecs for the same packet fields as the modern clients, in registration order. */
public record PacketCodec<T>(Function<FriendlyByteBuf, T> reader, BiConsumer<FriendlyByteBuf, T> writer) {
    public static final PacketCodec<Integer> VAR_INT = new PacketCodec<>(FriendlyByteBuf::readVarInt, FriendlyByteBuf::writeVarInt);
    public static final PacketCodec<Long> VAR_LONG = new PacketCodec<>(FriendlyByteBuf::readVarLong, FriendlyByteBuf::writeVarLong);
    public static final PacketCodec<Float> FLOAT = new PacketCodec<>(FriendlyByteBuf::readFloat, FriendlyByteBuf::writeFloat);
    public static final PacketCodec<BlockPos> POSITION = new PacketCodec<>(FriendlyByteBuf::readBlockPos, FriendlyByteBuf::writeBlockPos);
    public static final PacketCodec<Optional<UUID>> OPTIONAL_UUID = new PacketCodec<>(
            buf -> buf.readOptional(FriendlyByteBuf::readUUID),
            (buf, id) -> buf.writeOptional(id, FriendlyByteBuf::writeUUID));

    public T decode(FriendlyByteBuf buf) {
        return reader.apply(buf);
    }

    public void encode(FriendlyByteBuf buf, T value) {
        writer.accept(buf, value);
    }

    public <R> PacketCodec<R> map(Function<T, R> read, Function<R, T> write) {
        return new PacketCodec<>(buf -> read.apply(decode(buf)), (buf, value) -> encode(buf, write.apply(value)));
    }

    public static <T> PacketCodec<T> unit(T value) {
        return new PacketCodec<>(buf -> value, (buf, packet) ->
                com.hookahmod.HookahMod.LOGGER.debug("Encoded empty hookah packet type={}", packet.getClass().getSimpleName()));
    }

    public static <T, A> PacketCodec<T> composite(PacketCodec<A> a, Function<T, A> getter, Function<A, T> create) {
        return a.map(create, getter);
    }

    public static <T, A, B> PacketCodec<T> composite(PacketCodec<A> a, Function<T, A> getA,
                                                      PacketCodec<B> b, Function<T, B> getB,
                                                      BiFunction<A, B, T> create) {
        return new PacketCodec<>(buf -> create.apply(a.decode(buf), b.decode(buf)), (buf, value) -> {
            a.encode(buf, getA.apply(value));
            b.encode(buf, getB.apply(value));
        });
    }
}
