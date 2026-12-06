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
import com.hookahmod.smoking.ModAttachments;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(HookahMod.MOD_ID)
public final class HookahMod {

    public static final String MOD_ID = "hookahmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public HookahMod(IEventBus modBus, ModContainer container) {
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModFluids.FLUID_TYPES.register(modBus);
        ModFluids.FLUIDS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModMenuTypes.MENUS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModParticles.PARTICLES.register(modBus);
        ModAttachments.ATTACHMENTS.register(modBus);
        ModMobEffects.MOB_EFFECTS.register(modBus);
        ModLootModifiers.LOOT_MODIFIERS.register(modBus);
        ModRecipeSerializers.SERIALIZERS.register(modBus);

        modBus.addListener(NetworkHandler::register);
        modBus.addListener(ModCapabilities::register);
        modBus.addListener(HookahConfig::onLoad);
        modBus.addListener(HookahConfig::onReload);
        modBus.addListener(HookahClientConfig::onLoad);
        modBus.addListener(HookahClientConfig::onReload);

        container.registerConfig(ModConfig.Type.SERVER, HookahConfig.SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, HookahClientConfig.SPEC);

        NeoForge.EVENT_BUS.register(ServerEvents.class);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, HookahUpperBlock::checkBaseBreak);

        LOGGER.info("Hookahs {} loaded on {}: registries, network handlers and configs registered",
                container.getModInfo().getVersion(), FMLEnvironment.dist);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
