package com.hookahmod.menu;

import com.hookahmod.HookahMod;
import com.hookahmod.block.HookahBlockEntity;
import com.hookahmod.item.AbstractTobaccoItem;
import com.hookahmod.item.HookahHoseItem;
import com.hookahmod.registry.ModItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;

public interface LegacyInventory extends IInventory {
    @Override default String getName() { return "container.hookahmod.hookah"; }
    @Override default ITextComponent getDisplayName() { return new TextComponentTranslation(getName()); }
    @Override default boolean hasCustomName() { return false; }
    @Override default int getInventoryStackLimit() { return 64; }
    @Override default void openInventory(EntityPlayer player) {
        HookahMod.LOGGER.debug("Opening hookah inventory player={}", player.getUniqueID());
    }
    @Override default void closeInventory(EntityPlayer player) {
        HookahMod.LOGGER.debug("Closing hookah inventory player={}", player.getUniqueID());
    }
    @Override default int getFieldCount() { return 0; }
    @Override default int getField(int index) { throw new IndexOutOfBoundsException(index); }
    @Override default void setField(int index, int value) { throw new IndexOutOfBoundsException(index); }
    @Override default boolean isItemValidForSlot(int index, ItemStack stack) {
        return switch (index) {
            case HookahBlockEntity.SLOT_HOSE -> stack.getItem() instanceof HookahHoseItem;
            case HookahBlockEntity.SLOT_TOBACCO -> stack.getItem() instanceof AbstractTobaccoItem;
            case HookahBlockEntity.SLOT_COAL -> stack.getItem() == ModItems.HOOKAH_CHARCOAL.get();
            case HookahBlockEntity.SLOT_WATER -> stack.getItem() == ModItems.HOOKAH_WATER_BOTTLE.get()
                    || stack.getItem() == ModItems.WHITE_MONSTER.get();
            default -> false;
        };
    }
}
