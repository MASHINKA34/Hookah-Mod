package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import com.hookahmod.integration.WhiteMonsterFluidHandler;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import org.jetbrains.annotations.Nullable;

public final class ModCapabilities {
    private ModCapabilities() {}

    public static void register(AttachCapabilitiesEvent<ItemStack> event) {
        ItemStack stack = event.getObject();
        if (!(stack.getItem() instanceof net.minecraft.world.item.BlockItem block)
                || !(block.getBlock() instanceof com.hookahmod.block.WhiteMonsterBlock)) return;
        var id = HookahMod.id("can_fluid");
        HookahMod.LOGGER.debug("Attaching Forge fluid handler item={} id={}", stack.getItem(), id);
        LazyOptional<IFluidHandlerItem> tank = LazyOptional.of(() -> new WhiteMonsterFluidHandler(stack));
        event.addCapability(id, new ICapabilityProvider() {
            @Override
            public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
                return ForgeCapabilities.FLUID_HANDLER_ITEM.orEmpty(cap, tank);
            }
        });
        event.addListener(tank::invalidate);
    }
}
