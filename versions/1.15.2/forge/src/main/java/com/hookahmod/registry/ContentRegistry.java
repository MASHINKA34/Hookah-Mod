package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistryEntry;

import java.util.function.Supplier;

/** Keeps construction behind the loader's registry events. */
public final class ContentRegistry<T extends IForgeRegistryEntry<T>> {
    private final DeferredRegister<T> entries;

    public ContentRegistry(IForgeRegistry<T> registry) {
        entries = DeferredRegister.create(registry, HookahMod.MOD_ID);
        HookahMod.LOGGER.debug("Created Forge registry queue type={}", registry.getRegistryName());
    }

    public <V extends T> Supplier<V> register(String name, Supplier<V> factory) {
        HookahMod.LOGGER.debug("Queuing Forge registry entry id={}", name);
        return entries.register(name, factory);
    }

    public void bind(IEventBus bus) {
        HookahMod.LOGGER.debug("Binding Forge registry entries count={}", entries.getEntries().size());
        entries.register(bus);
    }
}
