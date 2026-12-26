package com.hookahmod.client;

import com.hookahmod.HookahMod;
import net.fabricmc.fabric.api.event.client.ClientSpriteRegistryCallback;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import java.util.Random;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public final class ObjModels extends ForwardingBakedModel {
    private final List<BakedQuad> quads;
    private final boolean separateIcon;

    private ObjModels(BakedModel base, List<BakedQuad> quads, boolean separateIcon) {
        this.wrapped = base;
        this.quads = List.copyOf(quads);
        this.separateIcon = separateIcon;
    }

    static void register() {
        // The 1.14 atlas only discovers sprites referenced from JSON. The OBJ has a separate material library.
        ClientSpriteRegistryCallback.registerBlockAtlas((atlas, sprites) -> {
            var resources = Minecraft.getInstance().getResourceManager();
            var textures = resources.listResources("textures/block/luxury_hookah_preview",
                    name -> name.endsWith(".png"));
            for (var id : textures) { if (!HookahMod.MOD_ID.equals(id.getNamespace())) continue;
                var name = id.getPath();
                sprites.register(HookahMod.id(name.substring("textures/".length(), name.length() - 4)));
            }
            HookahMod.LOGGER.debug("Registered Fabric preview textures count={}", textures.size());
        });
        HookahMod.LOGGER.debug("Registered Fabric OBJ models for cans and preview hookah");
    }

    public static final class Loader {
        private final ObjGeometry models = new ObjGeometry(name ->
                LegacyModelResources.open(name));

        public BakedModel bake(BakedModel base, ResourceLocation id, ModelState state, TextureAtlas atlas) {
            return ObjModels.bake(models, base, id, state, atlas);
        }
    }

    private static BakedModel bake(ObjGeometry models, BakedModel base, ResourceLocation id, ModelState state, TextureAtlas atlas) {
        if (base == null || base instanceof ObjModels) return base;
        boolean item = id instanceof ModelResourceLocation top && "inventory".equals(top.getVariant());

        if (id == null || !HookahMod.MOD_ID.equals(id.getNamespace())) return base;
        String path = (item ? "item/" : "") + id.getPath();
        if (!models.contains(path) && item) path = "block/" + id.getPath();
        if (!models.contains(path)) return base;
        var sprites = new HashMap<String, TextureAtlasSprite>();
        var quads = new ArrayList<BakedQuad>();
        var q = state.getRotation().getRotationQuaternion();
        var rotation = new Matrix4f().rotation(new org.joml.Quaternionf(q.i(), q.j(), q.k(), q.r()));
        models.bake(path, (texture, normal, vertices) -> {
            var sprite = sprites.computeIfAbsent(texture, name -> atlas.getSprite(new ResourceLocation(name)));
            quads.add(LegacyQuad.quad(rotation, sprite, normal, vertices));
        });
        return new ObjModels(base, quads, path.startsWith("item/"));
    }

    @Override public List<BakedQuad> getQuads(BlockState state, Direction side, Random random) {
        return side == null ? quads : List.of();
    }

    @Override public boolean isVanillaAdapter() { return true; }

    public BakedModel icon() {
        return separateIcon ? wrapped : this;
    }
}
