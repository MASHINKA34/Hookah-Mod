package com.hookahmod.client;

import com.hookahmod.item.HookahMouthpieceItem;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public final class ForgeMouthpieceItem extends HookahMouthpieceItem {
    public ForgeMouthpieceItem(Properties properties) { super(properties); }

    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(ClientSetup.mouthpieceExtensions());
    }
}
