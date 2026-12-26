package com.hookahmod.block;

import com.hookahmod.HookahMod;
import com.hookahmod.item.WornHookah;
import com.hookahmod.smoking.HookahProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Keeps vanilla's component transfer for names, upgrades and inventory when picking up a hookah. */
abstract class HookahStorage extends HookahEntityBase {
    protected final NonNullList<ItemStack> items = NonNullList.withSize(HookahBlockEntity.SLOT_COUNT, ItemStack.EMPTY);
    protected HookahProgress progress = HookahProgress.EMPTY;

    HookahStorage(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void saveItemsToStack(ItemStack stack) {
        stack.applyComponents(collectComponents());
        HookahMod.LOGGER.debug("Copied hookah components to item pos={} item={}", worldPosition, stack.getItem());
    }

    protected void readItemsFromStack(ItemStack stack) {
        applyComponentsFromItemStack(stack);
        HookahMod.LOGGER.debug("Read hookah components from item pos={} item={}", worldPosition, stack.getItem());
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        input.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
        CustomData data = components().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        var tag = data.copyTag();
        progress.write(tag);
        WornHookah.clearActivePlayer(tag);
        components.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
}
