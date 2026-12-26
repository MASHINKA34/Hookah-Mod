package com.hookahmod.recipe;

import com.google.gson.JsonObject;
import com.hookahmod.HookahMod;
import com.hookahmod.item.WornHookah;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapedRecipes;

public final class HookahUpgradeRecipe extends ShapedRecipes {
    private HookahUpgradeRecipe(ShapedRecipes base) {
        super(base.getGroup(), base.getWidth(), base.getHeight(),
                base.getIngredients(), base.getRecipeOutput());
    }

    @Override public ItemStack getCraftingResult(InventoryCrafting input) {
        for (int i = 0; i < input.getSizeInventory(); i++) {
            var stack = input.getStackInSlot(i);
            if (!WornHookah.isHookahStack(stack)) continue;
            var result = getRecipeOutput().copy();
            if (stack.hasTagCompound()) result.setTagCompound(stack.getTagCompound().copy());
            WornHookah.setActivePlayerUuid(result, null);
            HookahMod.LOGGER.debug("Upgraded hookah recipe={} source={} result={}", getRegistryName(), stack.getItem(), result.getItem());
            return result;
        }
        HookahMod.LOGGER.debug("Missing base hookah for upgrade recipe={}", getRegistryName());
        return ItemStack.EMPTY;
    }

    public static final class Factory implements net.minecraftforge.common.crafting.IRecipeFactory {
        @Override public HookahUpgradeRecipe parse(net.minecraftforge.common.crafting.JsonContext context, JsonObject json) {
            var base = ShapedRecipes.deserialize(json);
            HookahMod.LOGGER.debug("Loaded upgrade recipe output={}", base.getRecipeOutput());
            return new HookahUpgradeRecipe(base);
        }
    }
}
