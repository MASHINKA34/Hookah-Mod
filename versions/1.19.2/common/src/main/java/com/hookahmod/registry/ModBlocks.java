package com.hookahmod.registry;

import net.minecraft.core.Registry;
import com.hookahmod.block.HookahBlock;
import com.hookahmod.block.HookahUpperBlock;
import com.hookahmod.block.HookahLightBlock;
import com.hookahmod.block.LuxuryHookahPreviewBlock;
import com.hookahmod.block.ModCropBlock;
import com.hookahmod.block.WhiteMonsterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.level.material.Material;

import java.util.function.Supplier;

public final class ModBlocks {

    public static final ContentRegistry<Block> BLOCKS = new ContentRegistry<>(Registry.BLOCK_REGISTRY);

    public static final Supplier<HookahLightBlock> HOOKAH_LIGHT = BLOCKS.register(
            "hookah_light",
            () -> new HookahLightBlock(BlockBehaviour.Properties.copy(Blocks.LIGHT).noLootTable())
    );

    public static final Supplier<HookahUpperBlock> HOOKAH_UPPER = BLOCKS.register("hookah_upper",
            () -> new HookahUpperBlock(BlockBehaviour.Properties.of(Material.HEAVY_METAL).strength(2.5F).sound(SoundType.METAL)
                    .noOcclusion().dynamicShape().noLootTable()));

    public static final Supplier<HookahBlock> HOOKAH = BLOCKS.register(
            "hookah",
            () -> new HookahBlock(BlockBehaviour.Properties.of(Material.HEAVY_METAL, MaterialColor.METAL)
                    .strength(2.5F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(HookahBlock.HAS_COAL) ? 8 : 0))
    );

    public static final Supplier<LuxuryHookahPreviewBlock> LUXURY_HOOKAH_PREVIEW = BLOCKS.register(
            "luxury_hookah_preview",
            () -> new LuxuryHookahPreviewBlock(BlockBehaviour.Properties.of(Material.METAL, MaterialColor.COLOR_PURPLE)
                    .strength(2.5F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> 6))
    );

    public static final Supplier<ModCropBlock> TOBACCO_CROP = BLOCKS.register(
            "tobacco_crop",
            () -> new ModCropBlock(cropProperties(), ModItems.TOBACCO_SEED)
    );

    public static final Supplier<ModCropBlock> MINT_CROP = BLOCKS.register(
            "mint_crop",
            () -> new ModCropBlock(cropProperties(), ModItems.MINT_SEED)
    );

    public static final Supplier<ModCropBlock> LAVENDER_CROP = BLOCKS.register(
            "lavender_crop",
            () -> new ModCropBlock(cropProperties(), ModItems.LAVENDER_SEED)
    );

    public static final Supplier<WhiteMonsterBlock> WHITE_MONSTER = BLOCKS.register(
            "white_monster",
            () -> new WhiteMonsterBlock(BlockBehaviour.Properties.of(Material.METAL, MaterialColor.QUARTZ)
                    .strength(0.3F)
                    .sound(SoundType.METAL)
                    .noOcclusion())
    );

    public static final Supplier<WhiteMonsterBlock> EMPTY_WHITE_MONSTER = BLOCKS.register(
            "empty_white_monster",
            () -> new WhiteMonsterBlock(BlockBehaviour.Properties.of(Material.METAL, MaterialColor.QUARTZ)
                    .strength(0.3F)
                    .sound(SoundType.METAL)
                    .noOcclusion())
    );

    private static BlockBehaviour.Properties cropProperties() {
        return BlockBehaviour.Properties.of(Material.PLANT, MaterialColor.PLANT)
                .noCollission()
                .randomTicks()
                .instabreak()
                .sound(SoundType.CROP);
    }

    private ModBlocks() {}
}
