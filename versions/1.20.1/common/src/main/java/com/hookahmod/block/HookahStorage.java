package com.hookahmod.block;

import com.hookahmod.HookahMod;
import com.hookahmod.item.HookahItemData;
import com.hookahmod.item.WornHookah;
import com.hookahmod.smoking.HookahProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

abstract class HookahStorage extends HookahEntityBase {
    private static final String ITEM_TAG = "HookahStack";
    protected final NonNullList<ItemStack> items = NonNullList.withSize(HookahBlockEntity.SLOT_COUNT, ItemStack.EMPTY);
    protected HookahProgress progress = HookahProgress.EMPTY;
    private CompoundTag attributes = new CompoundTag();

    HookahStorage(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void saveItemsToStack(ItemStack stack) {
        stack.getOrCreateTag().merge(attributes);
        WornHookah.setItems(stack, items);
        progress.write(stack);
        HookahItemData.update(stack, WornHookah::clearActivePlayer);
        HookahMod.LOGGER.debug("Copied placed hookah to NBT item pos={} item={}", worldPosition, stack.getItem());
    }

    protected void readItemsFromStack(ItemStack stack) {
        // Preserve the name, enchantments and other item attributes, never a second inventory or live session.
        attributes = stack.hasTag() ? stack.getTag().copy() : new CompoundTag();
        attributes.remove(HookahItemData.INVENTORY);
        attributes.remove(HookahItemData.DATA);
        var values = WornHookah.getItems(stack);
        for (int i = 0; i < items.size(); i++) items.set(i, values.get(i));
        HookahMod.LOGGER.debug("Restored hookah NBT item pos={} slots={}", worldPosition, values.size());
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        attributes = tag.getCompound(ITEM_TAG).copy();
        HookahMod.LOGGER.debug("Read placed hookah attributes pos={} found={}", worldPosition, tag.contains(ITEM_TAG));
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!attributes.isEmpty()) tag.put(ITEM_TAG, attributes.copy());
        HookahMod.LOGGER.debug("Saved placed hookah attributes pos={} empty={}", worldPosition, attributes.isEmpty());
    }
}
