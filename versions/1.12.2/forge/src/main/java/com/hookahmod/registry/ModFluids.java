package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

public final class ModFluids {
    public static final Fluid SWEET_WATER = create("sweet_water", 0xFFF4FBFF, 1000, 1000);
    public static final Fluid WHITE_MONSTER = create("white_monster", 0xFFE9F8FF, 1020, 1100);

    private static Fluid create(String name, int tint, int density, int viscosity) {
        return new Fluid("hookahmod." + name, new ResourceLocation("blocks/water_still"),
                new ResourceLocation("blocks/water_flow"), tint).setDensity(density).setViscosity(viscosity);
    }

    public static void register() {
        for (Fluid fluid : new Fluid[]{SWEET_WATER, WHITE_MONSTER}) {
            if (!FluidRegistry.registerFluid(fluid)) {
                HookahMod.LOGGER.error("Duplicate fluid name={}", fluid.getName());
                throw new IllegalStateException("Duplicate fluid " + fluid.getName());
            }
            HookahMod.LOGGER.info("Registered fluid name={}", fluid.getName());
        }
    }

    private ModFluids() {}
}
