package com.hookahmod.loot;

import com.google.gson.JsonObject;
import com.hookahmod.HookahMod;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.JSONUtils;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.conditions.ILootCondition;
import net.minecraftforge.common.loot.GlobalLootModifierSerializer;
import net.minecraftforge.common.loot.LootModifier;

import java.util.List;

public final class AddItemLootModifier extends LootModifier {
    private final Item item;
    private final float chance;

    private AddItemLootModifier(ILootCondition[] conditions, Item item, float chance) {
        super(conditions);
        this.item = item;
        this.chance = chance;
    }

    @Override
    protected List<ItemStack> doApply(List<ItemStack> loot, LootContext context) {
        float roll = context.getRandom().nextFloat();
        if (roll < chance) loot.add(new ItemStack(item));
        HookahMod.LOGGER.debug("Rolled loot item={} chance={} roll={} added={}", item, chance, roll, roll < chance);
        return loot;
    }

    public static final class Serializer extends GlobalLootModifierSerializer<AddItemLootModifier> {
        @Override
        public AddItemLootModifier read(ResourceLocation id, JsonObject json, ILootCondition[] conditions) {
            try {
                Item item = JSONUtils.getAsItem(json, "item");
                float chance = JSONUtils.getAsFloat(json, "chance");
                HookahMod.LOGGER.debug("Loaded loot rule id={} item={} chance={}", id, item, chance);
                return new AddItemLootModifier(conditions, item, chance);
            } catch (RuntimeException error) {
                HookahMod.LOGGER.error("Cannot load hookah loot rule id={}", id, error);
                throw error;
            }
        }
    }
}
