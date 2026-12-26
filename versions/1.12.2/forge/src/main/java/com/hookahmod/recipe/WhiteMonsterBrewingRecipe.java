package com.hookahmod.recipe;

import com.hookahmod.registry.ModItems;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.brewing.BrewingRecipe;

public class WhiteMonsterBrewingRecipe extends BrewingRecipe {

    public WhiteMonsterBrewingRecipe(ItemStack ingredient) {
        super(
                new ItemStack(ModItems.SWEET_WATER.get()),
                ingredient,
                new ItemStack(ModItems.WHITE_MONSTER.get())
        );
    }
}
