package com.hookahmod.gametest;

import com.hookahmod.HookahMod;
import com.hookahmod.PlatformHooks;
import com.hookahmod.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder("hookahmod_tests")
@PrefixGameTestTemplate(false)
public class CraftingGameTests {
    private static CraftingInput bottleGrid(ItemStack bottle) {
        return CraftingInput.of(2, 2, List.of(new ItemStack(Items.GLASS), bottle,
                new ItemStack(Items.GLASS), new ItemStack(Items.GLASS)));
    }

    @GameTest(template = "empty")
    public static void sugarBrewsSweetWaterAndLeavesSwiftnessIntact(GameTestHelper helper) {
        var brewing = helper.getLevel().potionBrewing();
        var sugar = new ItemStack(Items.SUGAR);
        var water = PotionContents.createItemStack(Items.POTION, Potions.WATER);
        var awkward = PotionContents.createItemStack(Items.POTION, Potions.AWKWARD);
        var sweet = brewing.mix(sugar, water);
        var speed = brewing.mix(sugar, awkward).get(DataComponents.POTION_CONTENTS);
        HookahMod.LOGGER.info("Tested sugar brewing waterResult={} awkwardResult={}", sweet, speed);
        helper.assertTrue(sweet.is(ModItems.SWEET_WATER.get()), "Sugar and water must brew sweet water");
        helper.assertTrue(speed != null && speed.is(Potions.SWIFTNESS), "Sugar and awkward potion must brew swiftness");
        var coffee = PlatformHooks.isLoaded("croptopia")
                ? BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("croptopia", "coffee_beans")).orElseThrow()
                : Items.COCOA_BEANS;
        var drink = brewing.mix(new ItemStack(coffee), sweet);
        HookahMod.LOGGER.info("Tested drink brewing coffee={} result={}", coffee, drink);
        helper.assertTrue(drink.is(ModItems.WHITE_MONSTER.get()), "Sweet water and coffee must brew White Monster");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void waterAndThreeGlassProduceTwoBottles(GameTestHelper helper) {
        var level = helper.getLevel();
        var grid = bottleGrid(PotionContents.createItemStack(Items.POTION, Potions.WATER));
        var match = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level);
        helper.assertTrue(match.isPresent(), "Missing water bottle recipe");
        ItemStack result = match.orElseThrow().value().assemble(grid, level.registryAccess());
        HookahMod.LOGGER.debug("Tested water bottle recipe result={}", result);
        helper.assertTrue(result.is(ModItems.HOOKAH_WATER_BOTTLE.get()) && result.getCount() == 2,
                "One water potion and three glass must yield two hookah bottles");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void healingPotionCannotReplaceWater(GameTestHelper helper) {
        var level = helper.getLevel();
        var grid = bottleGrid(PotionContents.createItemStack(Items.POTION, Potions.HEALING));
        var match = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level);
        HookahMod.LOGGER.debug("Tested healing potion substitution match={}", match.map(r -> r.id()));
        helper.assertTrue(match.isEmpty(), "A healing potion must not match the water bottle recipe");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void onlyApplicableFlavorRecipesLoad(GameTestHelper helper) {
        var manager = helper.getLevel().getRecipeManager();
        boolean crops = PlatformHooks.isLoaded("croptopia");
        HookahMod.LOGGER.debug("Checking coffee and citrus recipe selection croptopia={}", crops);
        for (String id : List.of("tobacco_coffee", "tobacco_citrus")) {
            helper.assertTrue(manager.byKey(HookahMod.id(id)).isPresent() == crops, "Unexpected recipe state for " + id);
        }
        for (String id : List.of("tobacco_coffee_cocoa", "tobacco_citrus_carrot")) {
            helper.assertTrue(manager.byKey(HookahMod.id(id)).isPresent() != crops, "Unexpected fallback state for " + id);
        }
        helper.succeed();
    }
}
