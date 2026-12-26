package com.hookahmod;

import com.hookahmod.block.HookahBlockEntity;
import com.hookahmod.config.LegacyConfigSpec;
import com.hookahmod.effect.ModMobEffects;
import com.hookahmod.event.ServerEvents;
import com.hookahmod.menu.LegacyGuiHandler;
import com.hookahmod.network.NetworkHandler;
import com.hookahmod.registry.ModBlocks;
import com.hookahmod.registry.ModCapabilities;
import com.hookahmod.registry.ModFluids;
import com.hookahmod.registry.ModItems;
import com.hookahmod.registry.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.Logger;

@Mod(modid = HookahMod.MOD_ID, name = "Hookahs", useMetadata = true, acceptedMinecraftVersions = "[1.12.2]")
@Mod.EventBusSubscriber(modid = HookahMod.MOD_ID)
public final class HookahMod {
    @Mod.Instance(HookahMod.MOD_ID) public static HookahMod INSTANCE;
    public static final String MOD_ID = "hookahmod";
    public static final Logger LOGGER = LegacyLog.create(MOD_ID);

    public static ResourceLocation id(String path) { return new ResourceLocation(MOD_ID, path); }

    @Mod.EventHandler public void preInit(FMLPreInitializationEvent event) {
        LOGGER.info("Starting Hookahs {} Minecraft 1.12.2 on Forge side={}", event.getModMetadata().version, event.getSide());
        LegacyConfigSpec.init(event.getModConfigurationDirectory(), event.getSide().isClient());
        ModFluids.register();
        GameRegistry.registerTileEntity(HookahBlockEntity.class, id("hookah"));
        MinecraftForge.EVENT_BUS.register(ModCapabilities.class);
        MinecraftForge.EVENT_BUS.register(ServerEvents.class);
        NetworkHandler.register();
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new LegacyGuiHandler());
        LOGGER.info("Registered Hookahs network, menus and server events");
    }

    @SubscribeEvent public static void blocks(RegistryEvent.Register<Block> event) { ModBlocks.BLOCKS.bind(event.getRegistry()); }
    @SubscribeEvent public static void items(RegistryEvent.Register<Item> event) { ModItems.ITEMS.bind(event.getRegistry()); }
    @SubscribeEvent public static void sounds(RegistryEvent.Register<SoundEvent> event) { ModSounds.SOUNDS.bind(event.getRegistry()); }
    @SubscribeEvent public static void effects(RegistryEvent.Register<Potion> event) { ModMobEffects.MOB_EFFECTS.bind(event.getRegistry()); }

    @Mod.EventHandler public void init(FMLInitializationEvent event) {
        ServerEvents.registerBrewingRecipes();
        for (int meta = 0; meta <= 1; meta++) {
            GameRegistry.addSmelting(new ItemStack(Items.COAL, 1, meta), new ItemStack(ModItems.HOOKAH_CHARCOAL.get(), 4), 0.1F);
        }
        if (event.getSide().isClient()) com.hookahmod.client.ClientSetup.setup();
        LOGGER.info("Initialized Hookahs smelting=2 brewing=2 side={}", event.getSide());
    }

    @Mod.EventHandler public void stopping(FMLServerStoppingEvent event) {
        ServerEvents.stop(net.minecraftforge.fml.common.FMLCommonHandler.instance().getMinecraftServerInstance());
        LOGGER.info("Stopped Hookahs server");
    }
}
