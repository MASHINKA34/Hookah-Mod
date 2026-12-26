package com.hookahmod.recipe;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModItems;

import net.minecraft.potion.PotionUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.world.World;


/** Vanilla shapeless ingredients do not distinguish water from other potions. */
public final class WaterBottleRecipe extends net.minecraft.item.crafting.ShapelessRecipes {
    private WaterBottleRecipe() {
        super("", new ItemStack(ModItems.HOOKAH_WATER_BOTTLE.get(), 2), ingredients());
    }

    private static net.minecraft.util.NonNullList<net.minecraft.item.crafting.Ingredient> ingredients() {
        var glass = net.minecraft.item.crafting.Ingredient.fromItem(net.minecraft.item.Item.getItemFromBlock(net.minecraft.init.Blocks.GLASS));
        var water = PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM), PotionTypes.WATER);
        return net.minecraft.util.NonNullList.from(net.minecraft.item.crafting.Ingredient.EMPTY,
                glass, glass, glass, net.minecraft.item.crafting.Ingredient.fromStacks(water));
    }

    public static final class Factory implements net.minecraftforge.common.crafting.IRecipeFactory {
        @Override public WaterBottleRecipe parse(net.minecraftforge.common.crafting.JsonContext context, com.google.gson.JsonObject json) {
            HookahMod.LOGGER.debug("Loaded water bottle recipe");
            return new WaterBottleRecipe();
        }
    }

    public static boolean water(ItemStack stack) {
        return stack.getItem().equals(Items.POTIONITEM) && PotionUtils.getPotionFromItem(stack) == PotionTypes.WATER;
    }

    @Override public boolean matches(InventoryCrafting input, World level) {
        int glass = 0, water = 0;
        for (int i = 0; i < input.getSizeInventory(); i++) {
            var stack = input.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            if (stack.getItem().equals(net.minecraft.item.Item.getItemFromBlock(net.minecraft.init.Blocks.GLASS))) glass++;
            else if (water(stack)) water++;
            else return false;
        }
        return water == 1 && glass == 3;
    }

    @Override public ItemStack getCraftingResult(InventoryCrafting input) {
        HookahMod.LOGGER.debug("Crafting hookah water bottles count=2");
        return new ItemStack(ModItems.HOOKAH_WATER_BOTTLE.get(), 2);
    }
}
