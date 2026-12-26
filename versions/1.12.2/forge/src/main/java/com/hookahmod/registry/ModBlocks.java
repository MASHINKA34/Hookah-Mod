package com.hookahmod.registry;


import com.hookahmod.block.HookahBlock;
import com.hookahmod.block.HookahUpperBlock;
import com.hookahmod.block.HookahLightBlock;
import com.hookahmod.block.LuxuryHookahPreviewBlock;
import com.hookahmod.block.ModCropBlock;
import com.hookahmod.block.WhiteMonsterBlock;
import net.minecraft.block.Block;
import java.util.function.Supplier;

public final class ModBlocks {

    public static final ContentRegistry<Block> BLOCKS = new ContentRegistry<>(net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS);

    public static final Supplier<HookahLightBlock> HOOKAH_LIGHT = BLOCKS.register(
            "hookah_light",
            () -> new HookahLightBlock());

    public static final Supplier<HookahUpperBlock> HOOKAH_UPPER = BLOCKS.register("hookah_upper",
            () -> new HookahUpperBlock());

    public static final Supplier<HookahBlock> HOOKAH = BLOCKS.register(
            "hookah",
            () -> new HookahBlock());

    public static final Supplier<LuxuryHookahPreviewBlock> LUXURY_HOOKAH_PREVIEW = BLOCKS.register(
            "luxury_hookah_preview",
            () -> new LuxuryHookahPreviewBlock());

    public static final Supplier<ModCropBlock> TOBACCO_CROP = BLOCKS.register(
            "tobacco_crop",
            () -> new ModCropBlock(ModItems.TOBACCO_SEED, ModItems.HOOKAH_TOBACCO)
    );

    public static final Supplier<ModCropBlock> MINT_CROP = BLOCKS.register(
            "mint_crop",
            () -> new ModCropBlock(ModItems.MINT_SEED, ModItems.MINT)
    );

    public static final Supplier<ModCropBlock> LAVENDER_CROP = BLOCKS.register(
            "lavender_crop",
            () -> new ModCropBlock(ModItems.LAVENDER_SEED, ModItems.LAVENDER)
    );

    public static final Supplier<WhiteMonsterBlock> WHITE_MONSTER = BLOCKS.register(
            "white_monster",
            () -> new WhiteMonsterBlock());

    public static final Supplier<WhiteMonsterBlock> EMPTY_WHITE_MONSTER = BLOCKS.register(
            "empty_white_monster",
            () -> new WhiteMonsterBlock());

    private ModBlocks() {}
}
