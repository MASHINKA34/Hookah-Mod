package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Instantiate in registry order so item factories can safely reference registered blocks. */
public final class ContentRegistry<T extends IForgeRegistryEntry<T>> {
    private final IForgeRegistry<T> registry;
    private final List<Entry<? extends T>> entries = new ArrayList<>();

    private static final class Entry<V> implements Supplier<V> {
        final String path;
        final Supplier<V> factory;
        V value;

        Entry(String path, Supplier<V> factory) { this.path = path; this.factory = factory; }

        @Override public V get() {
            if (value == null) throw new IllegalStateException("Hookahs entry requested before registration: " + path);
            return value;
        }

        void create() { value = factory.get(); }
    }

    public ContentRegistry(IForgeRegistry<T> registry) { this.registry = registry; }

    public <V extends T> Supplier<V> register(String name, Supplier<V> factory) {
        Entry<V> entry = new Entry<>(name, factory);
        entries.add(entry);
        return entry;
    }

    public void bind(IForgeRegistry<T> target) {
        long start = System.nanoTime();
        if (registry != target) throw new IllegalArgumentException("Expected " + registry + ", received " + target);
        var type = registry.getRegistrySuperType().getSimpleName();
        HookahMod.LOGGER.info("Registering Hookahs type={} count={}", type, entries.size());
        for (var entry : entries) {
            try {
                entry.create();
                T value = entry.get();
                value.setRegistryName(HookahMod.id(entry.path));
                if (value instanceof Item item) item.setTranslationKey("hookahmod." + entry.path);
                if (value instanceof Block block) block.setTranslationKey("hookahmod." + entry.path);
                if (value instanceof Potion potion) potion.setPotionName("effect.hookahmod." + entry.path);
                target.register(value);
                HookahMod.LOGGER.debug("Registered type={} id={}", type, value.getRegistryName());
            } catch (RuntimeException | Error failure) {
                HookahMod.LOGGER.error("Registration failed type={} id={}", type, entry.path, failure);
                throw failure;
            }
        }
        HookahMod.LOGGER.info("Registered type={} count={} durationMs={}", type, entries.size(),
                (System.nanoTime() - start) / 1_000_000);
    }
}
