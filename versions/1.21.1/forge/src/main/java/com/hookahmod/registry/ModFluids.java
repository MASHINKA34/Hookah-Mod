package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModFluids {

    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, HookahMod.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, HookahMod.MOD_ID);

    public static final RegistryObject<FluidType> SWEET_WATER_TYPE = FLUID_TYPES.register(
            "sweet_water",
            () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("fluid_type.hookahmod.sweet_water")
                    .density(1000)
                    .viscosity(1000)) {
                @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions> consumer) {
                    consumer.accept(com.hookahmod.client.ClientSetup.fluidExtensions(0xFFF4FBFF));
                }
            }
    );
    public static final RegistryObject<FluidType> WHITE_MONSTER_TYPE = FLUID_TYPES.register(
            "white_monster",
            () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("fluid_type.hookahmod.white_monster")
                    .density(1020)
                    .viscosity(1100)) {
                @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions> consumer) {
                    consumer.accept(com.hookahmod.client.ClientSetup.fluidExtensions(0xFFE9F8FF));
                }
            }
    );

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
        return new ForgeFlowingFluid.Properties(SWEET_WATER_TYPE, SWEET_WATER, FLOWING_SWEET_WATER);
    }

    private static ForgeFlowingFluid.Properties whiteMonsterProperties() {
        return new ForgeFlowingFluid.Properties(WHITE_MONSTER_TYPE, WHITE_MONSTER, FLOWING_WHITE_MONSTER);
    }

    private ModFluids() {}
}
