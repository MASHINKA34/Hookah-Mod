package com.hookahmod.item;

import com.hookahmod.HookahMod;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

abstract class AnimatedMouthpiece extends Item implements IAnimatable {
    private static final String CONTROLLER = "mouthpiece";
    private final AnimationFactory factory = new AnimationFactory(this);

    protected AnimatedMouthpiece(Properties props) {
        super(props);
        HookahMod.LOGGER.debug("Using vanilla item use updates for legacy mouthpiece animation");
    }

    @Override public AnimationFactory getFactory() {
        return factory;
    }

    @Override public void registerControllers(AnimationData data) {
        HookahMod.LOGGER.debug("Registering mouthpiece controller={}", CONTROLLER);
        data.addAnimationController(new AnimationController<>(this, CONTROLLER, 2, AnimatedMouthpiece::keepPlaying));
    }

    private static <P extends IAnimatable> PlayState keepPlaying(AnimationEvent<P> event) {
        return PlayState.CONTINUE;
    }

    protected final void triggerMouthpieceAnimation(World level, PlayerEntity player, ItemStack stack, String triggerName) {
        // GeckoLib 3.0.9 has no animation channel. The server already
        // synchronizes the active hand and item use state to tracking clients.
        HookahMod.LOGGER.debug("Mouthpiece action={} player={} client={} item={}",
                triggerName, player.getUUID(), level.isClientSide, stack.getItem());
    }

    public static void playDraw(ItemStack stack, boolean drawing) {
        if (!(stack.getItem() instanceof AnimatedMouthpiece item)) return;
        int id = java.util.Objects.hash(stack);
        var controller = item.factory.getOrCreateAnimationData(id).getAnimationControllers().get(CONTROLLER);
        String animation = "animation.hookah_mouthpiece." + (drawing ? "smoking" : "return");
        HookahMod.LOGGER.debug("Playing legacy animation={} stackId={}", animation, id);
        controller.markNeedsReload();
        controller.setAnimation(new AnimationBuilder().addAnimation(animation, false));
    }
}
