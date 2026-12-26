package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import com.hookahmod.loot.AddItemLootModifier;
import net.minecraftforge.common.loot.GlobalLootModifierSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModLootModifiers {
    public static final DeferredRegister<GlobalLootModifierSerializer<?>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.LOOT_MODIFIER_SERIALIZERS, HookahMod.MOD_ID);

    static {
        HookahMod.LOGGER.debug("Registering loot modifier {}:add_item", HookahMod.MOD_ID);
        LOOT_MODIFIERS.register("add_item", AddItemLootModifier.Serializer::new);
    }

    private ModLootModifiers() {}
}
