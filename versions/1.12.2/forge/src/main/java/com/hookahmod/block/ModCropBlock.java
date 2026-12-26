package com.hookahmod.block;

import com.hookahmod.HookahMod;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;
import java.util.function.Supplier;

public final class ModCropBlock extends BlockCrops {
    private final Supplier<? extends Item> seed;
    private final Supplier<? extends Item> crop;

    public ModCropBlock(Supplier<? extends Item> seed, Supplier<? extends Item> crop) {
        this.seed = seed;
        this.crop = crop;
    }

    @Override protected Item getSeed() { return seed.get(); }
    @Override protected Item getCrop() { return crop.get(); }

    @Override public void getDrops(NonNullList<ItemStack> drops, IBlockAccess level, BlockPos pos, IBlockState state, int fortune) {
        Random random = level instanceof World world ? world.rand : RANDOM;
        int seeds = 1;
        if (isMaxAge(state)) {
            drops.add(new ItemStack(getCrop(), random.nextInt(6) + 1));
            for (int i = 0; i < 3 + fortune; i++) if (random.nextFloat() < 0.5714286F) seeds++;
        }
        drops.add(new ItemStack(getSeed(), seeds));
        HookahMod.LOGGER.debug("Harvested crop={} pos={} age={} fortune={} seeds={}", getRegistryName(), pos, getAge(state), fortune, seeds);
    }
}
