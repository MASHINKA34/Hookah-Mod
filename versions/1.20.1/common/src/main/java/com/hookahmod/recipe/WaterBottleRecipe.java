package com.hookahmod.recipe;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModItems;
import com.hookahmod.registry.ModRecipeSerializers;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/** Vanilla shapeless ingredients do not distinguish water from other potions. */
public final class WaterBottleRecipe extends CustomRecipe {
    private static final Supplier<SimpleCraftingRecipeSerializer<WaterBottleRecipe>> SERIALIZER =
            ModRecipeSerializers.SERIALIZERS.register("water_bottle",
                    () -> new SimpleCraftingRecipeSerializer<>(WaterBottleRecipe::new));

    public static void register() {
        HookahMod.LOGGER.debug("Registered water bottle recipe serializer");
    }

    private WaterBottleRecipe(ResourceLocation id, CraftingBookCategory category) { super(id, category); }

    public static boolean water(ItemStack stack) {
        return stack.is(Items.POTION) && PotionUtils.getPotion(stack) == Potions.WATER;
    }

    @Override public boolean matches(CraftingContainer input, Level level) {
        int glass = 0, water = 0;
        for (int i = 0; i < input.getContainerSize(); i++) {
            var stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.is(Items.GLASS)) glass++;
            else if (water(stack)) water++;
            else return false;
        }
        return water == 1 && glass == 3;
    }

    @Override public boolean canCraftInDimensions(int width, int height) { return width * height >= 4; }
    @Override public RecipeSerializer<?> getSerializer() { return SERIALIZER.get(); }
    @Override public ItemStack assemble(CraftingContainer input, RegistryAccess access) {
        HookahMod.LOGGER.debug("Crafting hookah water bottles count=2");
        return new ItemStack(ModItems.HOOKAH_WATER_BOTTLE.get(), 2);
    }
}
