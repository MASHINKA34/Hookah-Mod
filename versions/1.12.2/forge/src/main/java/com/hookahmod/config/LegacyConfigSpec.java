package com.hookahmod.config;

import com.hookahmod.HookahMod;
import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Shared settings, persisted through the 1.12 Forge configuration API. */
public final class LegacyConfigSpec {
    private final List<Value<?>> values;
    private double[] local;

    public void restore() {
        if (local != null) {
            HookahMod.LOGGER.debug("Restoring local settings count={}", local.length);
            apply(local);
        }
    }

    private LegacyConfigSpec(List<Value<?>> values) { this.values = List.copyOf(values); }

    public static void init(File directory, boolean client) {
        HookahConfig.SPEC.read(new File(directory, "hookahmod-server.cfg"));
        HookahConfig.SPEC.local = HookahConfig.SPEC.snapshot();
        HookahConfig.onLoad(HookahConfig.SPEC);
        if (client) {
            HookahClientConfig.SPEC.read(new File(directory, "hookahmod-client.cfg"));
            HookahClientConfig.onLoad(HookahClientConfig.SPEC);
        }
    }

    private void read(File file) {
        long start = System.nanoTime();
        HookahMod.LOGGER.info("Reading Forge settings path={} count={}", file, values.size());
        try {
            var cfg = new Configuration(file);
            cfg.load();
            for (var entry : values) {
                int dot = entry.path.indexOf('.');
                String section = entry.path.substring(0, dot);
                String key = entry.path.substring(dot + 1);
                if (entry.initial instanceof Boolean v) {
                    entry.read(cfg.getBoolean(key, section, v, entry.comment));
                } else if (entry.initial instanceof Integer v) {
                    entry.read(cfg.getInt(key, section, v, (int) entry.min, (int) entry.max, entry.comment));
                } else {
                    entry.read(cfg.get(section, key, (Double) entry.initial, entry.comment, entry.min, entry.max).getDouble());
                }
            }
            boolean save = cfg.hasChanged();
            if (save) cfg.save();
            HookahMod.LOGGER.info("Loaded settings path={} saved={} durationMs={}", file, save,
                    (System.nanoTime() - start) / 1_000_000);
        } catch (RuntimeException error) {
            HookahMod.LOGGER.error("Cannot load settings path={}", file, error);
            throw error;
        }
    }

    public double[] snapshot() { return values.stream().mapToDouble(Value::number).toArray(); }

    public void apply(double[] settings) {
        if (settings.length != values.size()) throw new IllegalArgumentException("Wrong setting count " + settings.length);
        for (int i = 0; i < settings.length; i++) values.get(i).fromNumber(settings[i]);
        HookahConfig.onReload(this);
        HookahMod.LOGGER.info("Applied server settings count={}", settings.length);
    }

    abstract static class Value<T> {
        final T initial;
        final double min;
        final double max;
        String path;
        String comment;
        T current;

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
