package com.hookahmod.item;

import com.hookahmod.HookahMod;
import com.hookahmod.block.HookahBlockEntity;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Consumer;

/** Replace the inventory compound on each edit so open menus notice external updates. */
public final class HookahItemData {
    public static final String INVENTORY = "HookahItems";
    public static final String DATA = "HookahData";

    private HookahItemData() {}

    static CompoundTag contents(ItemStack stack) {
        return stack.getTagElement(INVENTORY);
    }

    static void copyInto(ItemStack stack, NonNullList<ItemStack> items) {
        CompoundTag tag = contents(stack);
        items.clear();
        if (tag != null) ContainerHelper.loadAllItems(tag, items);
        HookahMod.LOGGER.debug("Read hookah inventory item={} hasTag={}", stack.getItem(), tag != null);
    }

    static void store(ItemStack stack, List<ItemStack> items) {
        var slots = NonNullList.<ItemStack>create();
        slots.addAll(items);
        stack.addTagElement(INVENTORY, ContainerHelper.saveAllItems(new CompoundTag(), slots));
        HookahMod.LOGGER.debug("Stored hookah inventory in NBT item={} slots={}", stack.getItem(), items.size());
    }

    static ItemStack itemAt(ItemStack stack, int slot) {
        if (slot < 0 || slot >= HookahBlockEntity.SLOT_COUNT) return ItemStack.EMPTY;
        var items = NonNullList.withSize(HookahBlockEntity.SLOT_COUNT, ItemStack.EMPTY);
        copyInto(stack, items);
        return items.get(slot);
    }

    public static CompoundTag read(ItemStack stack) {
        CompoundTag tag = stack.getTagElement(DATA);
        return tag == null ? new CompoundTag() : tag.copy();
    }

    public static void update(ItemStack stack, Consumer<CompoundTag> change) {
        var tag = read(stack);
        change.accept(tag);
        stack.addTagElement(DATA, tag);
        HookahMod.LOGGER.debug("Updated hookah NBT item={}", stack.getItem());
    }
}
