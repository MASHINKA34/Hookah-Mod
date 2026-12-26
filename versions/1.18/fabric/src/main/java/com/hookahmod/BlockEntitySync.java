package com.hookahmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.fabricmc.fabric.api.event.registry.RegistryAttributeHolder;
import net.minecraft.core.Registry;

public final class BlockEntitySync implements ModInitializer {
    @Override public void onInitialize() {
        // 1.18 sends the block entity type as a numeric ID. Fabric API 0.44
        // leaves this registry unsynced, so different mod orders corrupt updates.
        var types = RegistryAttributeHolder.get(Registry.BLOCK_ENTITY_TYPE);
        boolean synced = types.hasAttribute(RegistryAttribute.SYNCED);
        if (!synced) types.addAttribute(RegistryAttribute.SYNCED);
        HookahMod.LOGGER.info("Fabric block entity registry synchronization enabled alreadySynced={}", synced);
    }
}
