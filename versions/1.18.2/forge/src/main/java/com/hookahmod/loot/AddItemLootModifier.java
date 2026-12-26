package com.hookahmod.loot;

import com.google.gson.JsonObject;
import com.hookahmod.HookahMod;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.GlobalLootModifierSerializer;
import net.minecraftforge.common.loot.LootModifier;

import java.util.List;

public final class AddItemLootModifier extends LootModifier {
    private final Item item;
    private final float chance;

    private AddItemLootModifier(LootItemCondition[] conditions, Item item, float chance) {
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
        public AddItemLootModifier read(ResourceLocation id, JsonObject json, LootItemCondition[] conditions) {
            try {
                Item item = GsonHelper.getAsItem(json, "item");
                float chance = GsonHelper.getAsFloat(json, "chance");
                HookahMod.LOGGER.debug("Loaded loot rule id={} item={} chance={}", id, item, chance);
                return new AddItemLootModifier(conditions, item, chance);
            } catch (RuntimeException error) {
                HookahMod.LOGGER.error("Cannot load hookah loot rule id={}", id, error);
                throw error;
            }
        }

        @Override
        public JsonObject write(AddItemLootModifier rule) {
            JsonObject json = makeConditions(rule.conditions);
            json.addProperty("item", Registry.ITEM.getKey(rule.item).toString());
            json.addProperty("chance", rule.chance);
            HookahMod.LOGGER.debug("Serialized loot item={} chance={}", rule.item, rule.chance);
            return json;
        }
    }
}
