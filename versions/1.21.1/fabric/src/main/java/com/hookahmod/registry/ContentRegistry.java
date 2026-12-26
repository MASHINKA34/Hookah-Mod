package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/** Defer creation until the loader has populated prerequisite registries. */
public final class ContentRegistry<T> {
    private final ResourceKey<Registry<T>> key;
    private final List<Entry<? extends T>> entries = new ArrayList<>();
    private boolean bound;

    public ContentRegistry(ResourceKey<Registry<T>> key) {
        this.key = key;
    }

    public <V extends T> Supplier<V> register(String name, Supplier<V> factory) {
        if (bound) throw new IllegalStateException("Late registration of " + name + " in " + key.location());
        Entry<V> entry = new Entry<>(name, factory);
        entries.add(entry);
        return entry;
    }

    public void bind(Registry<T> registry) {
        if (bound || !registry.key().equals(key)) {
            throw new IllegalStateException("Invalid registration for " + key.location() + " bound=" + bound);
        }
        bound = true;
        long start = System.nanoTime();
        HookahMod.LOGGER.debug("Binding Fabric registry type={} count={}", key.location(), entries.size());
        for (Entry<? extends T> entry : entries) entry.bind(registry);
        HookahMod.LOGGER.debug("Bound Fabric registry type={} count={} durationMs={}",
                key.location(), entries.size(), (System.nanoTime() - start) / 1_000_000);
    }

    private final class Entry<V extends T> implements Supplier<V> {
        private final String name;
        private final Supplier<V> factory;
        private V value;

        private Entry(String name, Supplier<V> factory) {
            this.name = name;
            this.factory = factory;
        }

        private void bind(Registry<T> registry) {
            HookahMod.LOGGER.debug("Registering Fabric entry type={} id={}", key.location(), name);
            value = Registry.register(registry, HookahMod.id(name), factory.get());
        }

        @Override public V get() {
            return Objects.requireNonNull(value, () -> "Early access to " + key.location() + "/" + name);
        }
    }
}
