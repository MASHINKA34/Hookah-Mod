package com.hookahmod.recipe;

import com.google.gson.JsonObject;
import com.hookahmod.HookahMod;
import com.hookahmod.item.WornHookah;
import com.hookahmod.registry.ModRecipeSerializers;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

public final class HookahUpgradeRecipe extends ShapedRecipe {
    private HookahUpgradeRecipe(ShapedRecipe base) {
        super(base.getId(), base.getGroup(), base.category(), base.getWidth(), base.getHeight(),
                base.getIngredients(), base.getResultItem(null), base.showNotification());
    }

    @Override public ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
        for (int i = 0; i < input.getContainerSize(); i++) {
            var stack = input.getItem(i);
            if (!WornHookah.isHookahStack(stack)) continue;
            var result = getResultItem(registries).copy();
            if (stack.hasTag()) result.setTag(stack.getTag().copy());
            WornHookah.setActivePlayerUuid(result, null);
            HookahMod.LOGGER.debug("Upgraded hookah recipe={} source={} result={}", getId(), stack.getItem(), result.getItem());
            return result;
        }
        HookahMod.LOGGER.debug("Missing base hookah for upgrade recipe={}", getId());
        return ItemStack.EMPTY;
    }

    @Override public RecipeSerializer<?> getSerializer() { return ModRecipeSerializers.HOOKAH_UPGRADE.get(); }

    public static final class Serializer implements RecipeSerializer<HookahUpgradeRecipe> {
        @Override public HookahUpgradeRecipe fromJson(ResourceLocation id, JsonObject json) {
            HookahMod.LOGGER.debug("Reading hookah upgrade recipe id={}", id);
            return new HookahUpgradeRecipe(SHAPED_RECIPE.fromJson(id, json));
        }

        @Override public HookahUpgradeRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            HookahMod.LOGGER.debug("Receiving hookah upgrade recipe id={}", id);
            return new HookahUpgradeRecipe(SHAPED_RECIPE.fromNetwork(id, buffer));
        }

        @Override public void toNetwork(FriendlyByteBuf buffer, HookahUpgradeRecipe recipe) {
            HookahMod.LOGGER.debug("Sending hookah upgrade recipe id={}", recipe.getId());
            SHAPED_RECIPE.toNetwork(buffer, recipe);
        }
    }
}
