package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/** Keeps construction behind the loader's registry events. */
public final class ContentRegistry<T> {
    private final DeferredRegister<T> entries;

    public ContentRegistry(ResourceKey<Registry<T>> key) {
        entries = DeferredRegister.create(key, HookahMod.MOD_ID);
        HookahMod.LOGGER.debug("Created NeoForge registry queue type={}", key.location());
    }

    public <V extends T> Supplier<V> register(String name, Supplier<V> factory) {
        HookahMod.LOGGER.debug("Queuing NeoForge registry entry id={}", name);
        return entries.register(name, factory);
    }

    public void bind(IEventBus bus) {
        HookahMod.LOGGER.debug("Binding NeoForge registry entries count={}", entries.getEntries().size());
        entries.register(bus);
    }
}
