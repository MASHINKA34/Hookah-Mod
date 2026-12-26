package com.hookahmod.item;

import com.hookahmod.HookahMod;
import com.hookahmod.client.HookahMouthpieceRenderer;
import net.minecraft.world.item.Item;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.RenderProvider;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** GeckoLib 4.4 requests the item renderer lazily on the logical client. */
abstract class FabricAnimatedItem extends Item implements GeoItem {
    private final Supplier<Object> provider = GeoItem.makeRenderer(this);

    protected FabricAnimatedItem(Properties properties) {
        super(properties);
    }

    @Override public Supplier<Object> getRenderProvider() {
        return provider;
    }

    @Override public void createRenderer(Consumer<Object> consumer) {
        HookahMod.LOGGER.debug("Creating Fabric mouthpiece renderer");
        consumer.accept(new RenderProvider() {
            private final HookahMouthpieceRenderer renderer = new HookahMouthpieceRenderer();

            @Override public HookahMouthpieceRenderer getCustomRenderer() {
                return renderer;
            }
        });
    }
}
