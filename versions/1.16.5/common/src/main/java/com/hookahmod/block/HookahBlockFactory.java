package com.hookahmod.block;

import com.hookahmod.HookahMod;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;

interface HookahBlockFactory extends EntityBlock {
    @Override default BlockEntity newBlockEntity(BlockGetter level) {
        HookahMod.LOGGER.debug("Creating hookah block entity for world={}", level.getClass().getName());
        return new HookahBlockEntity();
    }
}
