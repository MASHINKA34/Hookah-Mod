package com.hookahmod.event;

import com.hookahmod.HookahMod;
import com.hookahmod.recipe.SweetWaterBrewingRecipe;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.brewing.VanillaBrewingRecipe;

import java.util.Collections;
import java.util.List;

public final class BrewingOrder {
    private BrewingOrder() {}

    // Forge 1.12-1.20 registers vanilla first and only exposes a read-only recipe list.
    // Water + sugar must match our narrow recipe before vanilla converts it to a mundane potion.
    public static void registerSweetWater() {
        var recipe = new SweetWaterBrewingRecipe();
        BrewingRecipeRegistry.addRecipe(recipe);
        try {
            var field = BrewingRecipeRegistry.class.getDeclaredField("recipes");
            field.setAccessible(true);
            var recipes = (List<?>) field.get(null);
            int index = recipes.indexOf(recipe);
            if (index < 0) throw new IllegalStateException("Sweet water recipe was not registered");
            int vanilla = 0;
            while (vanilla < index && !(recipes.get(vanilla) instanceof VanillaBrewingRecipe)) vanilla++;
            if (vanilla < index) Collections.rotate(recipes.subList(vanilla, index + 1), 1);
            HookahMod.LOGGER.info("Registered sweet water recipe index={} previousIndex={} total={}", vanilla, index, recipes.size());
        } catch (ReflectiveOperationException | RuntimeException error) {
            HookahMod.LOGGER.error("Could not prioritize sweet water over vanilla brewing registry={}",
                    BrewingRecipeRegistry.class.getName(), error);
            throw new IllegalStateException("Cannot register sweet water before the vanilla sugar recipe", error);
        }
    }
}
