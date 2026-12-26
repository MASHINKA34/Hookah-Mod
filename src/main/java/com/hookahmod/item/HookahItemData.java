package com.hookahmod.item;

import com.hookahmod.HookahMod;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.List;
import java.util.function.Consumer;

/** Stack storage for versions with vanilla item components. */
public final class HookahItemData {
    private HookahItemData() {}

    static ItemContainerContents contents(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
    }

    static void copyInto(ItemStack stack, NonNullList<ItemStack> items) {
        contents(stack).copyInto(items);
    }

    static void store(ItemStack stack, List<ItemStack> items) {
        stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
        HookahMod.LOGGER.debug("Stored hookah inventory in item components item={} slots={}", stack.getItem(), items.size());
    }

    static ItemStack itemAt(ItemStack stack, int slot) {
        return contents(stack).stream().skip(slot).findFirst().orElse(ItemStack.EMPTY);
    }

    public static CompoundTag read(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static void update(ItemStack stack, Consumer<CompoundTag> change) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, change);
        HookahMod.LOGGER.debug("Updated hookah data components item={}", stack.getItem());
    }
}
