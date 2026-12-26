package com.hookahmod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class LegacyWorld {
    private LegacyWorld() {}

    public static Vec3 center(BlockPos pos) {
        return new Vec3(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5);
    }

    public static Vec3 position(Entity entity, float delta) {
        return new Vec3(entity.xo + (entity.getX() - entity.xo) * delta,
                entity.yo + (entity.getY() - entity.yo) * delta,
                entity.zo + (entity.getZ() - entity.zo) * delta);
    }

    public static InteractionResultHolder<ItemStack> success(ItemStack stack, boolean client) {
        HookahMod.LOGGER.debug("Using legacy item id={} client={}", stack.getDescriptionId(), client);
        return client ? InteractionResultHolder.success(stack) : InteractionResultHolder.consume(stack);
    }
}
