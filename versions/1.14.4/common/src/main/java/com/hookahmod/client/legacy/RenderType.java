package com.hookahmod.client.legacy;

import net.minecraft.resources.ResourceLocation;

public record RenderType(ResourceLocation texture, boolean translucent, boolean cull) {
    public static RenderType entitySolid(ResourceLocation texture) { return new RenderType(texture, false, true); }
    public static RenderType entityCutout(ResourceLocation texture) { return new RenderType(texture, false, true); }
    public static RenderType entityCutoutNoCull(ResourceLocation texture) { return new RenderType(texture, false, false); }
    public static RenderType entityTranslucent(ResourceLocation texture) { return new RenderType(texture, true, false); }
    public static RenderType lines() { return new RenderType(null, true, false); }
}
