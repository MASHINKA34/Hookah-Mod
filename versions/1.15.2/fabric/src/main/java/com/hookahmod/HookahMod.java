package com.hookahmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import com.hookahmod.effect.ModMobEffects;
import com.hookahmod.event.ServerEvents;
import com.hookahmod.network.NetworkHandler;
import com.hookahmod.registry.ModBlockEntities;
import com.hookahmod.registry.ModBlocks;
import com.hookahmod.registry.ModCreativeTabs;
import com.hookahmod.registry.ModFluids;
import com.hookahmod.registry.ModItems;
import com.hookahmod.registry.ModLootModifiers;
import com.hookahmod.registry.ModMenuTypes;
import com.hookahmod.registry.ModParticles;
import com.hookahmod.registry.ModRecipeSerializers;
import com.hookahmod.registry.ModSounds;
import com.hookahmod.smoking.ModAttachments;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.Logger;


public final class HookahMod implements ModInitializer {

    public static final String MOD_ID = "hookahmod";
    public static final Logger LOGGER = LegacyLog.create(MOD_ID);

    @Override public void onInitialize() {
        long start = System.nanoTime();
        var loader = FabricLoader.getInstance();
        var version = loader.getModContainer(MOD_ID).orElseThrow().getMetadata().getVersion().getFriendlyString();
        LOGGER.info("Starting Hookahs {} on Fabric side={}", version, loader.getEnvironmentType());
        ModBlocks.BLOCKS.bind(Registry.BLOCK);
        ModItems.ITEMS.bind(Registry.ITEM);
        ModFluids.FLUIDS.bind(Registry.FLUID);
        ModBlockEntities.BLOCK_ENTITIES.bind(Registry.BLOCK_ENTITY_TYPE);
        ModMenuTypes.register();
        ModSounds.SOUNDS.bind(Registry.SOUND_EVENT);
        ModParticles.PARTICLES.bind(Registry.PARTICLE_TYPE);
        ModMobEffects.MOB_EFFECTS.bind(Registry.MOB_EFFECT);
        ModCreativeTabs.register();
        com.hookahmod.recipe.WaterBottleRecipe.register();
        ModRecipeSerializers.SERIALIZERS.bind(Registry.RECIPE_SERIALIZER);
        ModLootModifiers.register();
        ModAttachments.register();
        LOGGER.debug("Fabric Transfer API unavailable on this version, using hookah fluid recipes");
        NetworkHandler.register();
        ServerEvents.register();

        com.hookahmod.config.LegacyConfigSpec.init(loader);
        LOGGER.info("Hookahs {} loaded on Fabric durationMs={}", version, (System.nanoTime() - start) / 1_000_000);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
