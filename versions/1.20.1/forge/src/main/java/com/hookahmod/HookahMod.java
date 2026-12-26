package com.hookahmod;

import com.hookahmod.block.HookahUpperBlock;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.common.MinecraftForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(HookahMod.MOD_ID)
public final class HookahMod {

    public static final String MOD_ID = "hookahmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public HookahMod(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        var container = context.getContainer();
        LOGGER.info("Starting Hookahs {} on Forge side={}", container.getModInfo().getVersion(), FMLEnvironment.dist);
        ModBlocks.BLOCKS.bind(modBus);
        ModItems.ITEMS.bind(modBus);
        ModFluids.FLUID_TYPES.register(modBus);
        ModFluids.FLUIDS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.bind(modBus);
        ModMenuTypes.MENUS.register(modBus);
        ModCreativeTabs.TABS.bind(modBus);
        ModSounds.SOUNDS.bind(modBus);
        ModParticles.PARTICLES.bind(modBus);
        ModMobEffects.MOB_EFFECTS.bind(modBus);
        ModLootModifiers.LOOT_MODIFIERS.register(modBus);
        com.hookahmod.recipe.WaterBottleRecipe.register();
        ModRecipeSerializers.SERIALIZERS.bind(modBus);

        NetworkHandler.register();
        modBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) ->
                event.enqueueWork(ServerEvents::registerBrewingRecipes));
        MinecraftForge.EVENT_BUS.addGenericListener(net.minecraft.world.item.ItemStack.class, ModCapabilities::register);
        modBus.addListener(HookahConfig::onLoad);
        modBus.addListener(HookahClientConfig::onLoad);
        modBus.addListener(HookahMod::onReload);

        context.registerConfig(ModConfig.Type.SERVER, HookahConfig.SPEC);
        context.registerConfig(ModConfig.Type.CLIENT, HookahClientConfig.SPEC);

        MinecraftForge.EVENT_BUS.register(ServerEvents.class);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, HookahUpperBlock::checkBaseBreak);

        LOGGER.info("Hookahs {} loaded on {}: registries, network handlers and configs registered",
                container.getModInfo().getVersion(), FMLEnvironment.dist);
    }

    private static void onReload(net.minecraftforge.fml.event.config.ModConfigEvent.Reloading event) {
        var config = event.getConfig();
        // The asynchronous TOML watcher can fire once more after server shutdown.
        if (config.getSpec() == HookahConfig.SPEC && HookahConfig.SPEC.isLoaded()) {
            HookahConfig.onReload(event);
        } else if (config.getSpec() == HookahClientConfig.SPEC && HookahClientConfig.SPEC.isLoaded()) {
            HookahClientConfig.onReload(event);
        } else {
            LOGGER.debug("Ignoring late reload for unloaded config file={}", config.getFileName());
            return;
        }
        LOGGER.info("Reloaded Forge config file={}", config.getFileName());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
