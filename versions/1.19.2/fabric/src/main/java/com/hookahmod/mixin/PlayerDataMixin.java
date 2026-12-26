package com.hookahmod.mixin;

import com.hookahmod.smoking.ModAttachments;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class PlayerDataMixin implements ModAttachments.Holder {
    @Unique private final ModAttachments hookahmod$state = new ModAttachments();

    @Override public ModAttachments hookahmod$data() {
        return hookahmod$state;
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void hookahmod$read(CompoundTag root, CallbackInfo ci) {
        hookahmod$state.read(root);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void hookahmod$write(CompoundTag root, CallbackInfo ci) {
        hookahmod$state.write(root);
    }
}
