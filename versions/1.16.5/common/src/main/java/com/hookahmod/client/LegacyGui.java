package com.hookahmod.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class LegacyGui {
    private LegacyGui() {}

    public static void blit(PoseStack pose, ResourceLocation texture, int x, int y, float u, float v,
                            int width, int height, int textureWidth, int textureHeight) {
        Minecraft.getInstance().getTextureManager().bind(texture);
        GuiComponent.blit(pose, x, y, u, v, width, height, textureWidth, textureHeight);
    }

    public static void blit(PoseStack pose, ResourceLocation texture, int x, int y, int width, int height,
                            float u, float v, int sourceWidth, int sourceHeight, int textureWidth, int textureHeight) {
        Minecraft.getInstance().getTextureManager().bind(texture);
        GuiComponent.blit(pose, x, y, width, height, u, v, sourceWidth, sourceHeight, textureWidth, textureHeight);
    }

    static void item(PoseStack pose, ItemStack stack, int x, int y) {
        com.hookahmod.HookahMod.LOGGER.debug("Drawing hookah guide item={} x={} y={}", stack.getItem(), x, y);
        RenderSystem.pushMatrix();
        try {
            RenderSystem.multMatrix(pose.last().pose());
            Minecraft.getInstance().getItemRenderer().renderAndDecorateItem(stack, x, y);
        } finally {
            RenderSystem.popMatrix();
        }
    }
}
