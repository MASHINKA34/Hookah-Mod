package com.hookahmod.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.hookahmod.HookahMod;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** TOML binding for the shared settings on Fabric releases predating Config API Port. */
public final class LegacyConfigSpec {
    private static final ResourceLocation SYNC = HookahMod.id("server_config");
    private final List<Value<?>> values;

    private LegacyConfigSpec(List<Value<?>> values) { this.values = List.copyOf(values); }

    public static void init(FabricLoader loader) {
        Path config = loader.getConfigDir();
        HookahConfig.SPEC.read(config.resolve("hookahmod-server.toml"));
        HookahConfig.onLoad(HookahConfig.SPEC);
        if (loader.getEnvironmentType() == EnvType.CLIENT) {
            HookahClientConfig.SPEC.read(config.resolve("hookahmod-client.toml"));
            HookahClientConfig.onLoad(HookahClientConfig.SPEC);
        }
        ServerPlayConnectionEvents.JOIN.register((connection, sender, server) -> {
            var data = PacketByteBufs.create();
            var values = HookahConfig.SPEC.values;
            data.writeVarInt(values.size());
            for (var entry : values) {
                data.writeUtf(entry.path);
                data.writeDouble(entry.number());
            }
            HookahMod.LOGGER.debug("Syncing server settings count={} player={} bytes={}",
                    values.size(), connection.player.getUUID(), data.readableBytes());
            sender.sendPacket(SYNC, data);
        });
    }

    private void read(Path path) {
        long start = System.nanoTime();
        HookahMod.LOGGER.info("Reading Fabric settings path={} count={}", path, values.size());
        try (var config = CommentedFileConfig.builder(path.toFile()).sync().build()) {
            boolean dirty = !Files.exists(path);
            if (!dirty) config.load();
            for (var entry : values) {
                if (config.contains(entry.path)) {
                    entry.read(config.get(entry.path));
                } else {
                    config.set(entry.path, entry.initial);
                    config.setComment(entry.path, entry.comment);
                    dirty = true;
                }
                entry.local = entry.number();
            }
            if (dirty) config.save();
            HookahMod.LOGGER.info("Loaded Fabric settings path={} saved={} durationMs={}",
                    path, dirty, (System.nanoTime() - start) / 1_000_000);
        } catch (RuntimeException failure) {
            HookahMod.LOGGER.error("Cannot load Fabric settings path={}", path, failure);
            throw failure;
        }
    }

    public static final class Client {
        private Client() {}

        public static void register() {
            if (!ClientPlayNetworking.registerGlobalReceiver(SYNC, (game, handler, data, sender) -> {
                var entries = HookahConfig.SPEC.values;
                int count = data.readVarInt();
                if (count != entries.size()) {
                    HookahMod.LOGGER.error("Server settings mismatch received={} expected={}", count, entries.size());
                    throw new IllegalStateException("Incompatible Hookahs server settings");
                }
                double[] snapshot = new double[count];
                for (int i = 0; i < count; i++) {
                    String path = data.readUtf(128);
                    if (!path.equals(entries.get(i).path)) {
                        HookahMod.LOGGER.error("Unexpected server setting index={} path={}", i, path);
                        throw new IllegalArgumentException("Unexpected Hookahs setting " + path);
                    }
                    snapshot[i] = data.readDouble();
                }
                game.execute(() -> {
                    for (int i = 0; i < snapshot.length; i++) entries.get(i).fromNumber(snapshot[i]);
                    HookahConfig.onReload(HookahConfig.SPEC);
                    HookahMod.LOGGER.info("Applied server settings count={}", snapshot.length);
                });
            })) throw new IllegalStateException("Duplicate Hookahs settings receiver");
            ClientPlayConnectionEvents.DISCONNECT.register((listener, game) -> game.execute(() -> {
                for (var entry : HookahConfig.SPEC.values) entry.fromNumber(entry.local);
                HookahConfig.onReload(HookahConfig.SPEC);
                HookahMod.LOGGER.debug("Restored local Hookahs settings");
            }));
        }
    }

    abstract static class Value<T> {
        final T initial;
        final double min;
        final double max;
        String path;
        String comment;
        T current;
        double local;

        Value(T initial, double min, double max) {
            current = this.initial = initial;
            this.min = min;
            this.max = max;
        }

        public T get() { return current; }
        double number() { return current instanceof Boolean flag ? (flag ? 1 : 0) : ((Number) current).doubleValue(); }

        void read(Object value) {
            if (value instanceof Boolean flag && initial instanceof Boolean) fromNumber(flag ? 1 : 0);
            else if (value instanceof Number number && initial instanceof Number) fromNumber(number.doubleValue());
            else HookahMod.LOGGER.warn("Invalid setting type path={} expected={} default={}", path, initial.getClass(), initial);
        }

        void fromNumber(double n) {
            if (!Double.isFinite(n) || n < min || n > max || (!(initial instanceof Double) && n != Math.rint(n))) {
                HookahMod.LOGGER.warn("Invalid setting path={} value={} range=[{},{}] default={}", path, n, min, max, initial);
                current = initial;
                return;
            }
            current = convert(n);
        }

        abstract T convert(double n);
    }

    static final class BooleanValue extends Value<Boolean> {
        BooleanValue(boolean initial) { super(initial, 0, 1); }
        @Override Boolean convert(double n) { return n == 1; }
    }

    static final class DoubleValue extends Value<Double> {
        DoubleValue(double initial, double min, double max) { super(initial, min, max); }
        @Override Double convert(double n) { return n; }
    }

    static final class IntValue extends Value<Integer> {
        IntValue(int initial, int min, int max) { super(initial, min, max); }
        @Override Integer convert(double n) { return (int) n; }
    }

    static final class Builder {
        private final List<Value<?>> entries = new ArrayList<>();
        private String section;
        private String comment = "";

        Builder comment(String... lines) { comment = String.join("\n", lines); return this; }
        Builder push(String name) { section = name; comment = ""; return this; }
        void pop() { section = null; }
        BooleanValue define(String name, boolean value) { return bind(name, new BooleanValue(value)); }
        DoubleValue defineInRange(String name, double value, double min, double max) {
            return bind(name, new DoubleValue(value, min, max));
        }
        IntValue defineInRange(String name, int value, int min, int max) {
            return bind(name, new IntValue(value, min, max));
        }
        private <V extends Value<?>> V bind(String name, V entry) {
            entry.path = section + "." + name;
            entry.comment = comment;
            entries.add(entry);
            comment = "";
            return entry;
        }
        LegacyConfigSpec build() { return new LegacyConfigSpec(entries); }
    }
}
