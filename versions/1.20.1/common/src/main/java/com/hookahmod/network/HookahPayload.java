package com.hookahmod.network;

import net.minecraft.resources.ResourceLocation;

public interface HookahPayload {
    record Type<T extends HookahPayload>(ResourceLocation id) {}
    Type<? extends HookahPayload> type();
}
