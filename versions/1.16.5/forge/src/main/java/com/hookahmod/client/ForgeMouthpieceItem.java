package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.item.HookahMouthpieceItem;

public final class ForgeMouthpieceItem extends HookahMouthpieceItem {
    public ForgeMouthpieceItem(Properties properties) {
        super(properties.setISTER(() -> HookahMouthpieceRenderer::new));
        HookahMod.LOGGER.debug("Registered Forge mouthpiece renderer factory");
    }
}
