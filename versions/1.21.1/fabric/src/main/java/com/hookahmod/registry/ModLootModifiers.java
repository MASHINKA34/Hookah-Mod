package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

import java.util.List;

public final class ModLootModifiers {
    private ModLootModifiers() {}

    public static void register() {
        var seeds = List.of(ModItems.TOBACCO_SEED.get(), ModItems.MINT_SEED.get(), ModItems.LAVENDER_SEED.get());
        seeds.forEach(item -> CompostingChanceRegistry.INSTANCE.add(item, 0.3F));
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            var id = key.location();
            if (!id.getNamespace().equals("minecraft") || !(id.getPath().equals("blocks/tall_grass")
                    || id.getPath().equals("blocks/short_grass"))) return;
            for (var item : seeds) {
                float chance = item == ModItems.TOBACCO_SEED.get() ? 0.08F : 0.05F;
                table.withPool(LootPool.lootPool().add(LootItem.lootTableItem(item))
                        .when(LootItemRandomChanceCondition.randomChance(chance)));
                HookahMod.LOGGER.debug("Added seed drop table={} item={} chance={}", id, item, chance);
            }
        });
        HookahMod.LOGGER.debug("Registered Fabric grass loot and composting seeds={}", seeds.size());
    }
}
