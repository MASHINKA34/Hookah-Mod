package com.hookahmod;

import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeModConfigEvents;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.fml.config.ModConfig;
import com.hookahmod.config.HookahClientConfig;
import com.hookahmod.config.HookahConfig;
import com.hookahmod.effect.ModMobEffects;
import com.hookahmod.event.ServerEvents;
import com.hookahmod.network.NetworkHandler;
import com.hookahmod.registry.ModBlockEntities;
import com.hookahmod.registry.ModBlocks;
import com.hookahmod.registry.ModCreativeTabs;
import com.hookahmod.registry.ModCapabilities;
import com.hookahmod.registry.ModFluids;
import com.hookahmod.registry.ModItems;
import com.hookahmod.registry.ModLootModifiers;
import com.hookahmod.registry.ModMenuTypes;
import com.hookahmod.registry.ModParticles;
import com.hookahmod.registry.ModRecipeSerializers;
import com.hookahmod.registry.ModSounds;
import com.hookahmod.smoking.ModAttachments;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HookahMod implements ModInitializer {

    public static final String MOD_ID = "hookahmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override public void onInitialize() {
        long start = System.nanoTime();
        var loader = FabricLoader.getInstance();
        var version = loader.getModContainer(MOD_ID).orElseThrow().getMetadata().getVersion().getFriendlyString();
        LOGGER.info("Starting Hookahs {} on Fabric side={}", version, loader.getEnvironmentType());
        ModBlocks.BLOCKS.bind(BuiltInRegistries.BLOCK);
        ModItems.ITEMS.bind(BuiltInRegistries.ITEM);
        ModFluids.FLUIDS.bind(BuiltInRegistries.FLUID);
        ModBlockEntities.BLOCK_ENTITIES.bind(BuiltInRegistries.BLOCK_ENTITY_TYPE);
        ModMenuTypes.MENUS.bind(BuiltInRegistries.MENU);
        ModSounds.SOUNDS.bind(BuiltInRegistries.SOUND_EVENT);
        ModParticles.PARTICLES.bind(BuiltInRegistries.PARTICLE_TYPE);
        ModMobEffects.MOB_EFFECTS.bind(BuiltInRegistries.MOB_EFFECT);
        ModCreativeTabs.TABS.bind(BuiltInRegistries.CREATIVE_MODE_TAB);
        com.hookahmod.recipe.WaterBottleRecipe.register();
        ModRecipeSerializers.SERIALIZERS.bind(BuiltInRegistries.RECIPE_SERIALIZER);
        ModLootModifiers.register();
        ModAttachments.register();
        ModCapabilities.register();
        NetworkHandler.register();
        ServerEvents.register();

        NeoForgeModConfigEvents.loading(MOD_ID).register(config -> {
            HookahConfig.onLoad(config);
            HookahClientConfig.onLoad(config);
            LOGGER.info("Loaded Fabric config file={}", config.getFileName());
        });
        NeoForgeModConfigEvents.reloading(MOD_ID).register(config -> {
            HookahConfig.onReload(config);
            HookahClientConfig.onReload(config);
            LOGGER.info("Reloaded Fabric config file={}", config.getFileName());
        });
        NeoForgeConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.SERVER, HookahConfig.SPEC);
        NeoForgeConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.CLIENT, HookahClientConfig.SPEC);
        LOGGER.info("Hookahs {} loaded on Fabric durationMs={}", version, (System.nanoTime() - start) / 1_000_000);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
