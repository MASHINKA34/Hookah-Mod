package com.hookahmod.registry;

import com.hookahmod.block.HookahBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public final class ModBlockEntities {

    public static final ContentRegistry<BlockEntityType<?>> BLOCK_ENTITIES =
            new ContentRegistry<>(Registries.BLOCK_ENTITY_TYPE);

    public static final Supplier<BlockEntityType<HookahBlockEntity>> HOOKAH = BLOCK_ENTITIES.register(
            "hookah",
            () -> BlockEntityType.Builder.of(
                    HookahBlockEntity::new,
                    ModBlocks.HOOKAH.get(),
                    ModBlocks.LUXURY_HOOKAH_PREVIEW.get()
            ).build(null)
    );

    private ModBlockEntities() {}
}
