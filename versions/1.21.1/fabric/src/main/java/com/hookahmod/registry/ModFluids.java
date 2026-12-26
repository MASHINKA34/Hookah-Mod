package com.hookahmod.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.WaterFluid;

import java.util.function.Supplier;

public final class ModFluids {
    public static final ContentRegistry<Fluid> FLUIDS = new ContentRegistry<>(Registries.FLUID);
    public static final Supplier<Fluid> SWEET_WATER = FLUIDS.register("sweet_water", () -> new Drink(false));
    public static final Supplier<Fluid> FLOWING_SWEET_WATER = FLUIDS.register("flowing_sweet_water", () -> new Moving(false));
    public static final Supplier<Fluid> WHITE_MONSTER = FLUIDS.register("white_monster", () -> new Drink(true));
    public static final Supplier<Fluid> FLOWING_WHITE_MONSTER = FLUIDS.register("flowing_white_monster", () -> new Moving(true));

    private ModFluids() {}

    // Transfer fluids have no placeable bucket or world block.
    private static class Drink extends WaterFluid {
        private final boolean energy;
        Drink(boolean energy) { this.energy = energy; }
        @Override public Fluid getSource() { return energy ? WHITE_MONSTER.get() : SWEET_WATER.get(); }
        @Override public Fluid getFlowing() { return energy ? FLOWING_WHITE_MONSTER.get() : FLOWING_SWEET_WATER.get(); }
        @Override public Item getBucket() { return Items.AIR; }
        @Override public boolean isSame(Fluid other) { return other == getSource() || other == getFlowing(); }
        @Override protected boolean canConvertToSource(Level level) { return false; }
        @Override public BlockState createLegacyBlock(FluidState state) { return Blocks.AIR.defaultBlockState(); }
        @Override public boolean isSource(FluidState state) { return true; }
        @Override public int getAmount(FluidState state) { return 8; }
    }

    private static final class Moving extends Drink {
        Moving(boolean energy) { super(energy); }
        @Override protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }
        @Override public boolean isSource(FluidState state) { return false; }
        @Override public int getAmount(FluidState state) { return state.getValue(LEVEL); }
    }
}
