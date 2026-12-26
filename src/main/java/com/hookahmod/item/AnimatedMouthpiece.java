package com.hookahmod.item;

import com.hookahmod.HookahMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/** The animation API changes separately from the interaction and puff rules. */
abstract class AnimatedMouthpiece extends Item implements GeoItem {
    private static final RawAnimation SMOKING_ANIM =
            RawAnimation.begin().thenPlay("animation.hookah_mouthpiece.smoking");
    private static final RawAnimation RETURN_ANIM =
            RawAnimation.begin().thenPlay("animation.hookah_mouthpiece.return");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    protected AnimatedMouthpiece(Properties props) {
        super(props);
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        HookahMod.LOGGER.debug("Registering mouthpiece animation controller");
        controllers.add(
                new AnimationController<>(this, "controller", 2, state -> PlayState.STOP)
                        .triggerableAnim("smoking", SMOKING_ANIM)
                        .triggerableAnim("return", RETURN_ANIM)
        );
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    protected final void triggerMouthpieceAnimation(Level level, Player player, ItemStack stack, String triggerName) {
        if (level instanceof ServerLevel serverLevel) {
            long animId = GeoItem.getOrAssignId(stack, serverLevel);
            HookahMod.LOGGER.debug("Triggering mouthpiece animation={} id={} player={}", triggerName, animId, player.getUUID());
            this.triggerAnim(player, animId, "controller", triggerName);
        }
    }
}
