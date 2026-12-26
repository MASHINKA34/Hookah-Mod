package com.hookahmod.item;

import com.hookahmod.HookahMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.network.GeckoLibNetwork;
import software.bernie.geckolib3.network.ISyncable;
import software.bernie.geckolib3.util.GeckoLibUtil;

abstract class AnimatedMouthpiece extends Item implements IAnimatable, ISyncable {
    private static final String CONTROLLER = "mouthpiece";
    private final AnimationFactory factory = GeckoLibUtil.createFactory(this);

    protected AnimatedMouthpiece(Properties props) {
        super(props);
        GeckoLibNetwork.registerSyncable(this);
        HookahMod.LOGGER.debug("Registered mouthpiece animation sync");
    }

    @Override public AnimationFactory getFactory() {
        return factory;
    }

    @Override public void registerControllers(AnimationData data) {
        HookahMod.LOGGER.debug("Registering mouthpiece controller={}", CONTROLLER);
        data.addAnimationController(new AnimationController<>(this, CONTROLLER, 2, state -> PlayState.CONTINUE));
    }

    protected final void triggerMouthpieceAnimation(Level level, Player player, ItemStack stack, String triggerName) {
        if (!(level instanceof ServerLevel server)) return;
        int id = GeckoLibUtil.guaranteeIDForStack(stack, server);
        HookahMod.LOGGER.debug("Triggering mouthpiece animation={} id={} player={}", triggerName, id, player.getUUID());
        AnimationSync.send(player, this, id, "smoking".equals(triggerName) ? 1 : 0);
    }

    @Override public void onAnimationSync(int id, int state) {
        var controller = GeckoLibUtil.getControllerForID(factory, id, CONTROLLER);
        String animation = "animation.hookah_mouthpiece." + (state == 1 ? "smoking" : "return");
        HookahMod.LOGGER.debug("Playing mouthpiece animation={} id={} state={}", animation, id, state);
        controller.markNeedsReload();
        controller.setAnimation(new AnimationBuilder().addAnimation(animation, false));
    }
}
