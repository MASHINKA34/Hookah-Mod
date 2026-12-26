package com.hookahmod.client;

import com.hookahmod.HookahMod;
import net.minecraft.block.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.model.BakedQuad;
import net.minecraft.client.renderer.model.IBakedModel;
import net.minecraft.client.renderer.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.model.ItemOverrideList;
import net.minecraft.client.renderer.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.IModelData;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

/** Forge 28 has no JSON composite or perspective loaders. Bake each registered state from the OBJ layout. */
@Mod.EventBusSubscriber(modid = HookahMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CanModels extends BakedModelWrapper<IBakedModel> {
    private final List<BakedQuad> quads;
    private final boolean separateIcon;

    private CanModels(IBakedModel base, List<BakedQuad> quads, boolean separateIcon) {
        super(base);
        this.quads = List.copyOf(quads);
        this.separateIcon = separateIcon;
    }

    @SubscribeEvent public static void sprites(TextureStitchEvent.Pre event) {
        if (event.getMap() != Minecraft.getInstance().getTextureAtlas()) return;
        var resources = Minecraft.getInstance().getResourceManager();
        var textures = resources.listResources("textures/block/luxury_hookah_preview", name -> name.endsWith(".png"));
        int added = 0;
        for (var id : textures) {
            if (!HookahMod.MOD_ID.equals(id.getNamespace())) continue;
            var path = id.getPath();
            if (event.addSprite(HookahMod.id(path.substring(9, path.length() - 4)))) added++;
        }
        HookahMod.LOGGER.debug("Registered preview OBJ textures count={}", added);
    }

    @SubscribeEvent public static void bake(ModelBakeEvent event) {
        long start = System.nanoTime();
        HookahMouthpieceRenderer.reload();
        var geometry = new ObjGeometry(LegacyModelResources::open);
        var atlas = Minecraft.getInstance().getTextureAtlas();
        var sprites = new HashMap<String, TextureAtlasSprite>();
        int baked = 0;
        for (var entry : event.getModelRegistry().entrySet()) {
            if (!(entry.getKey() instanceof ModelResourceLocation id) || !id.getNamespace().equals(HookahMod.MOD_ID)) continue;
            var original = entry.getValue();
            String variant = id.getVariant();
            boolean item = variant.equals("inventory");
            if (item && id.getPath().equals("hookah_mouthpiece")) {
                entry.setValue(new BakedModelWrapper<IBakedModel>(original) {
                    @Override public ItemOverrideList getOverrides() { return ItemOverrideList.EMPTY; }
                    @Override public boolean doesHandlePerspectives() { return true; }
                    @Override public Pair<? extends IBakedModel, javax.vecmath.Matrix4f> handlePerspective(TransformType view) {
                        HookahMouthpieceRenderer.setView(view);
                        return original.handlePerspective(view);
                    }
                });
                continue;
            }

            String path = (item ? "item/" : "block/") + id.getPath();
            if (item && !geometry.contains(path)) path = "block/" + id.getPath();
            if (!geometry.contains(path)) continue;
            if (variant.equals("count=2") || variant.equals("count=3")) path += "_" + variant.charAt(6);
            int turns = switch (variant.split(",", 2)[0]) {
                case "facing=east" -> 1;
                case "facing=south" -> 2;
                case "facing=west" -> 3;
                default -> 0;
            };
            var rotation = new org.joml.Matrix4f().rotationY((float) (-turns * Math.PI / 2));
            var faces = new ArrayList<BakedQuad>();
            geometry.bake(path, (texture, normal, vertices) -> {
                var sprite = sprites.computeIfAbsent(texture, name -> atlas.getSprite(new ResourceLocation(name)));
                faces.add(LegacyQuad.quad(rotation, sprite, normal, vertices));
            });
            entry.setValue(new CanModels(original, faces, path.startsWith("item/")));
            HookahMod.LOGGER.debug("Baked legacy OBJ id={} layout={} faces={}", id, path, faces.size());
            baked++;
        }
        HookahMod.LOGGER.info("Baked legacy OBJ states={} textures={} durationMs={}", baked, sprites.size(),
                (System.nanoTime() - start) / 1_000_000);
    }

    @Override public List<BakedQuad> getQuads(BlockState state, Direction side, Random random) {
        return side == null ? quads : List.of();
    }

    @Override public List<BakedQuad> getQuads(BlockState state, Direction side, Random random, IModelData data) {
        return getQuads(state, side, random);
    }

    @Override public ItemOverrideList getOverrides() { return ItemOverrideList.EMPTY; }
    @Override public boolean doesHandlePerspectives() { return true; }
    @Override public Pair<? extends IBakedModel, javax.vecmath.Matrix4f> handlePerspective(TransformType view) {
        var transform = originalModel.handlePerspective(view);
        return separateIcon && view == TransformType.GUI ? transform : Pair.of(this, transform.getRight());
    }
}
