package com.hookahmod.integration;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.recipe.VanillaRecipeCategoryUid;
import mezz.jei.api.IModRegistry;

import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraft.potion.PotionUtils;
import net.minecraft.init.PotionTypes;

import java.util.List;

@JEIPlugin
public final class HookahJeiPlugin implements IModPlugin {

    @Override
    public void register(IModRegistry registration) {
        var factory = registration.getJeiHelpers().getVanillaRecipeFactory();
        ItemStack water = PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM), PotionTypes.WATER);
        var coffee = com.hookahmod.event.ServerEvents.coffeeIngredient();
        var sweetWater = factory.createBrewingRecipe(
                List.of(new ItemStack(Items.SUGAR)),
                water,
                new ItemStack(ModItems.SWEET_WATER.get())
        );
        var whiteMonster = factory.createBrewingRecipe(
                List.of(coffee),
                new ItemStack(ModItems.SWEET_WATER.get()),
                new ItemStack(ModItems.WHITE_MONSTER.get())
        );
        registration.addRecipes(List.of(sweetWater, whiteMonster), VanillaRecipeCategoryUid.BREWING);
        HookahMod.LOGGER.info("Registered JEI brewing recipes count=2 coffee={}", coffee);
    }
}
