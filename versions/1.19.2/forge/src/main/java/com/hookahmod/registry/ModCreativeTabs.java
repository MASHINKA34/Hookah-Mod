package com.hookahmod.registry;

import com.hookahmod.HookahMod;
import com.hookahmod.config.HookahClientConfig;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTabs {
    public static final CreativeModeTab HOOKAH_TAB = new CreativeModeTab(HookahMod.MOD_ID) {
        @Override public ItemStack makeIcon() {
            return ModItems.HOOKAH.get().getDefaultInstance();
        }

        @Override public void fillItemList(NonNullList<ItemStack> items) {
            super.fillItemList(items);
            if (!HookahClientConfig.showLuxuryPreview) items.removeIf(stack -> stack.is(ModItems.LUXURY_HOOKAH_PREVIEW.get()));
            HookahMod.LOGGER.debug("Populated creative tab count={} preview={}", items.size(), HookahClientConfig.showLuxuryPreview);
        }
    };

    private ModCreativeTabs() {}
}
