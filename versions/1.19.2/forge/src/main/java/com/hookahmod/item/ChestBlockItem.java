package com.hookahmod.item;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

abstract class ChestBlockItem extends BlockItem {
    protected ChestBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override public EquipmentSlot getEquipmentSlot(ItemStack stack) {
        return EquipmentSlot.CHEST;
    }
}
