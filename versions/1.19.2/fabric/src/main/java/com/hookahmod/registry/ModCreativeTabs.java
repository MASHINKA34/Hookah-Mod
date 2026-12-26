package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import com.hookahmod.config.HookahClientConfig;
import net.fabricmc.fabric.api.client.itemgroup.FabricItemGroupBuilder;
import net.minecraft.world.item.CreativeModeTab;

public final class ModCreativeTabs {
    public static final CreativeModeTab HOOKAH_TAB = FabricItemGroupBuilder.create(HookahMod.id("hookah"))
            .icon(() -> ModItems.HOOKAH.get().getDefaultInstance())
            .appendItems(output -> {
                output.add(ModItems.HOOKAH.get().getDefaultInstance());
                if (HookahClientConfig.showLuxuryPreview) output.add(ModItems.LUXURY_HOOKAH_PREVIEW.get().getDefaultInstance());
                output.add(ModItems.HOOKAH_LEATHER.get().getDefaultInstance());
                output.add(ModItems.HOOKAH_GOLD.get().getDefaultInstance());
                output.add(ModItems.HOOKAH_IRON.get().getDefaultInstance());
                output.add(ModItems.HOOKAH_DIAMOND.get().getDefaultInstance());
                output.add(ModItems.HOOKAH_NETHERITE.get().getDefaultInstance());
                output.add(ModItems.HOOKAH_FLASK.get().getDefaultInstance());
                output.add(ModItems.HOOKAH_SHAFT.get().getDefaultInstance());
                output.add(ModItems.HOOKAH_BOWL.get().getDefaultInstance());
                output.add(ModItems.HOOKAH_MOUTHPIECE.get().getDefaultInstance());
                output.add(ModItems.SHORT_HOOKAH_HOSE.get().getDefaultInstance());
                output.add(ModItems.LONG_HOOKAH_HOSE.get().getDefaultInstance());
                output.add(ModItems.HOOKAH_TOBACCO.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_POISON.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_FIRE.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_ICE.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_HEAL.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_ABYSS.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_HASHISH.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_PALPALYCH.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_APPLE.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_HONEY.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_CITRUS.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_COFFEE.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_MINER.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_TRAVELER.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_FISHER.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_MINT.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_LAVENDER.get().getDefaultInstance());
                output.add(ModItems.CHICKEN_POOP.get().getDefaultInstance());
                output.add(ModItems.WHITE_MONSTER.get().getDefaultInstance());
                output.add(ModItems.EMPTY_WHITE_MONSTER.get().getDefaultInstance());
                output.add(ModItems.SWEET_WATER.get().getDefaultInstance());
                output.add(ModItems.HOOKAH_CHARCOAL.get().getDefaultInstance());
                output.add(ModItems.HOOKAH_WATER_BOTTLE.get().getDefaultInstance());
                output.add(ModItems.TONOMETER.get().getDefaultInstance());
                output.add(ModItems.GUIDEBOOK.get().getDefaultInstance());
                output.add(ModItems.TOBACCO_SEED.get().getDefaultInstance());
                output.add(ModItems.MINT.get().getDefaultInstance());
                output.add(ModItems.MINT_SEED.get().getDefaultInstance());
                output.add(ModItems.LAVENDER.get().getDefaultInstance());
                output.add(ModItems.LAVENDER_SEED.get().getDefaultInstance());
                HookahMod.LOGGER.debug("Populated Fabric creative tab count={}", output.size());
            }).build();

    public static void register() {
        HookahMod.LOGGER.debug("Registered Fabric hookah creative tab");
    }

    private ModCreativeTabs() {}
}
