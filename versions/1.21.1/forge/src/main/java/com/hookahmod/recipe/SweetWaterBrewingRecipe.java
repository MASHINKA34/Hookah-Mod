package com.hookahmod.recipe;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.brewing.IBrewingRecipe;

public final class SweetWaterBrewingRecipe implements IBrewingRecipe {
    @Override public boolean isInput(ItemStack input) { return WaterBottleRecipe.water(input); }
    @Override public boolean isIngredient(ItemStack ingredient) { return ingredient.is(Items.SUGAR); }

    @Override public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
        if (!isInput(input) || !isIngredient(ingredient)) return ItemStack.EMPTY;
        HookahMod.LOGGER.debug("Brewing sweet water from a water potion");
        return new ItemStack(ModItems.SWEET_WATER.get());
    }
}
