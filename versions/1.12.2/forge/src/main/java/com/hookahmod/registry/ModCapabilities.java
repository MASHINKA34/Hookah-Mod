package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import com.hookahmod.integration.WhiteMonsterFluidHandler;
import net.minecraft.util.EnumFacing;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import javax.annotation.Nullable;

public final class ModCapabilities {
    private ModCapabilities() {}

    @SubscribeEvent public static void register(AttachCapabilitiesEvent<ItemStack> event) {
        ItemStack stack = event.getObject();
        if (!(stack.getItem() instanceof net.minecraft.item.ItemBlock block)
                || !(block.getBlock() instanceof com.hookahmod.block.WhiteMonsterBlock)) return;
        var id = HookahMod.id("can_fluid");
        HookahMod.LOGGER.debug("Attaching Forge fluid handler item={} id={}", stack.getItem(), id);
        IFluidHandlerItem tank = new WhiteMonsterFluidHandler(stack);
        event.addCapability(id, new ICapabilityProvider() {
            @Override public boolean hasCapability(Capability<?> cap, @Nullable EnumFacing side) {
                return cap == CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY;
            }

            @Override public <T> T getCapability(Capability<T> cap, @Nullable EnumFacing side) {
                return hasCapability(cap, side) ? CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY.cast(tank) : null;
            }
        });
    }
}
