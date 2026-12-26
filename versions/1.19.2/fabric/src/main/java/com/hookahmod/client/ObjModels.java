package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModBlocks;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.event.client.ClientSpriteRegistryCallback;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.renderer.texture.AtlasSet;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Vector3f;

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
        // The 1.19 atlas only discovers sprites referenced from JSON. The OBJ has a separate material library.
        ClientSpriteRegistryCallback.registerBlockAtlas((atlas, sprites) -> {
            var resources = Minecraft.getInstance().getResourceManager();
            var textures = resources.listResources("textures/block/luxury_hookah_preview",
                    id -> HookahMod.MOD_ID.equals(id.getNamespace()) && id.getPath().endsWith(".png"));
            for (var id : textures.keySet()) {
                var name = id.getPath();
                sprites.register(HookahMod.id(name.substring("textures/".length(), name.length() - 4)));
            }
            HookahMod.LOGGER.debug("Registered Fabric preview textures count={}", textures.size());
        });
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.LUXURY_HOOKAH_PREVIEW.get(), RenderType.translucent());
        HookahMod.LOGGER.debug("Registered Fabric OBJ models for cans and preview hookah");
    }

    public static final class Loader {
        private final ObjGeometry models = new ObjGeometry(name ->
                Minecraft.getInstance().getResourceManager().openAsReader(new ResourceLocation(name)));

        public BakedModel bake(BakedModel base, ResourceLocation id, ModelState state, AtlasSet atlas) {
            return ObjModels.bake(models, base, id, state, atlas);
        }
    }

    private static BakedModel bake(ObjGeometry models, BakedModel base, ResourceLocation id, ModelState state, AtlasSet atlas) {
        if (base == null || base instanceof ObjModels) return base;
        boolean item = id instanceof ModelResourceLocation top && "inventory".equals(top.getVariant());

        if (id == null || !HookahMod.MOD_ID.equals(id.getNamespace())) return base;
        String path = (item ? "item/" : "") + id.getPath();
        if (!models.contains(path) && item) path = "block/" + id.getPath();
        if (!models.contains(path)) return base;
        var sprites = new HashMap<String, TextureAtlasSprite>();
        var quads = new ArrayList<BakedQuad>();
        var rotation = LegacyTransforms.matrix(state.getRotation().getMatrix());
        models.bake(path, (texture, normal, vertices) -> {
            var sprite = sprites.computeIfAbsent(texture, name -> atlas.getSprite(
                    new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation(name))));
            quads.add(quad(rotation, sprite, normal, vertices));
        });
        return new ObjModels(base, quads, path.startsWith("item/"));
    }

    private static BakedQuad quad(Matrix4f rotation, TextureAtlasSprite sprite, float[] normal, float[] vertices) {
        var direction = rotation.transformDirection(new Vector3f(normal)).normalize();
        int packed = (Math.round(direction.x * 127) & 255) | ((Math.round(direction.y * 127) & 255) << 8)
                | ((Math.round(direction.z * 127) & 255) << 16);
        int[] data = new int[32];
        for (int i = 0; i < 4; i++) {
            int offset = 5 * i;
            var point = new Vector3f(vertices[offset], vertices[offset + 1], vertices[offset + 2]);
            rotation.transformPosition(point.sub(.5f, .5f, .5f)).add(.5f, .5f, .5f);
            data[i * 8] = Float.floatToRawIntBits(point.x);
            data[i * 8 + 1] = Float.floatToRawIntBits(point.y);
            data[i * 8 + 2] = Float.floatToRawIntBits(point.z);
            data[i * 8 + 3] = -1;
            data[i * 8 + 4] = Float.floatToRawIntBits(sprite.getU(16.0 * vertices[offset + 3]));
            data[i * 8 + 5] = Float.floatToRawIntBits(sprite.getV(16.0 * vertices[offset + 4]));
            data[i * 8 + 7] = packed;
        }
        return new BakedQuad(data, -1, Direction.getNearest(direction.x, direction.y, direction.z), sprite, true);
    }

    @Override public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
        return side == null ? quads : List.of();
    }

    @Override public boolean isVanillaAdapter() { return true; }

    public BakedModel icon() {
        return separateIcon ? wrapped : this;
    }
}
