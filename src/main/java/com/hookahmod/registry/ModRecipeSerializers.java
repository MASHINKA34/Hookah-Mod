package com.hookahmod.registry;

import com.hookahmod.recipe.HookahUpgradeRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.function.Supplier;

public final class ModRecipeSerializers {
    public static final ContentRegistry<RecipeSerializer<?>> SERIALIZERS = new ContentRegistry<>(Registries.RECIPE_SERIALIZER);
    public static final Supplier<HookahUpgradeRecipe.Serializer> HOOKAH_UPGRADE =
            SERIALIZERS.register("hookah_upgrade", HookahUpgradeRecipe.Serializer::new);

    private ModRecipeSerializers() {}
}
