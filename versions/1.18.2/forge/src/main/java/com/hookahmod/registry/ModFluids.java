package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import net.minecraft.core.Registry;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fluids.FluidAttributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ModFluids {

    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registry.FLUID_REGISTRY, HookahMod.MOD_ID);

    public static final RegistryObject<ForgeFlowingFluid.Source> SWEET_WATER = FLUIDS.register(
            "sweet_water",
            () -> new ForgeFlowingFluid.Source(sweetWaterProperties())
    );
    public static final RegistryObject<ForgeFlowingFluid.Flowing> FLOWING_SWEET_WATER = FLUIDS.register(
            "flowing_sweet_water",
            () -> new ForgeFlowingFluid.Flowing(sweetWaterProperties())
    );
    public static final RegistryObject<ForgeFlowingFluid.Source> WHITE_MONSTER = FLUIDS.register(
            "white_monster",
            () -> new ForgeFlowingFluid.Source(whiteMonsterProperties())
    );
    public static final RegistryObject<ForgeFlowingFluid.Flowing> FLOWING_WHITE_MONSTER = FLUIDS.register(
            "flowing_white_monster",
            () -> new ForgeFlowingFluid.Flowing(whiteMonsterProperties())
    );

    private static ForgeFlowingFluid.Properties sweetWaterProperties() {
        return new ForgeFlowingFluid.Properties(SWEET_WATER, FLOWING_SWEET_WATER,
                attributes("sweet_water", 0xFFF4FBFF, 1000, 1000));
    }

    private static ForgeFlowingFluid.Properties whiteMonsterProperties() {
        return new ForgeFlowingFluid.Properties(WHITE_MONSTER, FLOWING_WHITE_MONSTER,
                attributes("white_monster", 0xFFE9F8FF, 1020, 1100));
    }

    private static FluidAttributes.Builder attributes(String name, int tint, int density, int viscosity) {
        HookahMod.LOGGER.debug("Building fluid name={} density={} viscosity={}", name, density, viscosity);
        return FluidAttributes.builder(new ResourceLocation("block/water_still"), new ResourceLocation("block/water_flow"))
                .translationKey("fluid_type.hookahmod." + name).color(tint).density(density).viscosity(viscosity);
    }

    private ModFluids() {}
}
