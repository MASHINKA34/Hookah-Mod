package com.hookahmod.integration;

import com.hookahmod.registry.ModFluids;
import com.hookahmod.registry.ModItems;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;

public final class WhiteMonsterFluidHandler implements IFluidHandlerItem {

    public static final int CAPACITY = 250;
    private ItemStack container;

    public WhiteMonsterFluidHandler(ItemStack container) {
        this.container = container;
    }

    @Override
    public ItemStack getContainer() {
        return container;
    }

    @Override public net.minecraftforge.fluids.capability.IFluidTankProperties[] getTankProperties() {
        boolean full = container.getItem() == ModItems.WHITE_MONSTER.get();
        boolean single = container.getCount() == 1;
        return new net.minecraftforge.fluids.capability.IFluidTankProperties[]{
                new net.minecraftforge.fluids.capability.FluidTankProperties(
                        full ? new FluidStack(ModFluids.WHITE_MONSTER, CAPACITY) : null, CAPACITY, single && !full, single && full)
        };
    }

    @Override
    public int fill(FluidStack resource, boolean execute) {
        if (container.getCount() != 1
                || !container.getItem().equals(ModItems.EMPTY_WHITE_MONSTER.get())
                || resource.amount < CAPACITY
                || resource.getFluid() != ModFluids.WHITE_MONSTER) {
            return 0;
        }
        if (execute) {
            container = new ItemStack(ModItems.WHITE_MONSTER.get());
            com.hookahmod.HookahMod.LOGGER.debug("Filled White Monster amount={}", CAPACITY);
        }
        return CAPACITY;
    }

    @Override
    public FluidStack drain(FluidStack resource, boolean execute) {
        if (resource.getFluid() != ModFluids.WHITE_MONSTER || resource.amount < CAPACITY) {
            return null;
        }
        return drain(CAPACITY, execute);
    }

    @Override
    public FluidStack drain(int maxDrain, boolean execute) {
        if (container.getCount() != 1
                || !container.getItem().equals(ModItems.WHITE_MONSTER.get())
                || maxDrain < CAPACITY) {
            return null;
        }
        FluidStack drained = new FluidStack(ModFluids.WHITE_MONSTER, CAPACITY);
        if (execute) {
            container = new ItemStack(ModItems.EMPTY_WHITE_MONSTER.get());
            com.hookahmod.HookahMod.LOGGER.debug("Drained White Monster amount={}", CAPACITY);
        }
        return drained;
    }
}
