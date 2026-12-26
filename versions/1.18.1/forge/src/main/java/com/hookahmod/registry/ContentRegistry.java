package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistryEntry;
import net.minecraftforge.registries.RegistryManager;

import java.util.function.Supplier;

/** Keeps construction behind the loader's registry events. */
public final class ContentRegistry<T extends IForgeRegistryEntry<T>> {
    private final DeferredRegister<T> entries;

    public ContentRegistry(ResourceKey<Registry<T>> key) {
        entries = DeferredRegister.create(RegistryManager.ACTIVE.getRegistry(key), HookahMod.MOD_ID);
        HookahMod.LOGGER.debug("Created Forge registry queue type={}", key.location());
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
