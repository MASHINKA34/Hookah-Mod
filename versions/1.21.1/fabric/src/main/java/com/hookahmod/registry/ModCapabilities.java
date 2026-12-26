package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.EmptyItemFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.FullItemFluidStorage;

public final class ModCapabilities {
    private ModCapabilities() {}

    public static void register() {
        long volume = FluidConstants.BUCKET / 4;
        var drink = ModFluids.WHITE_MONSTER.get();
        var full = ModItems.WHITE_MONSTER.get();
        var empty = ModItems.EMPTY_WHITE_MONSTER.get();
        FluidStorage.ITEM.registerForItems((stack, context) ->
                new EmptyItemFluidStorage(context, full, drink, volume), empty);
        FluidStorage.ITEM.registerForItems((stack, context) ->
                new FullItemFluidStorage(context, empty, FluidVariant.of(drink), volume), full);
        HookahMod.LOGGER.debug("Registered Fabric can storage fluid={} volume={}", drink, volume);
    }
}
