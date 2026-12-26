package com.hookahmod.client;

import com.hookahmod.HookahMod;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/** Forge 28 has no JSON composite or perspective loaders. Bake each registered state from the OBJ layout. */
@Mod.EventBusSubscriber(modid = HookahMod.MOD_ID, value = Side.CLIENT)
public final class CanModels extends BakedModelWrapper<IBakedModel> {
    private final List<BakedQuad> quads;
    private final boolean separateIcon;

    private CanModels(IBakedModel base, List<BakedQuad> quads, boolean separateIcon) {
        super(base);
        this.quads = List.copyOf(quads);
        this.separateIcon = separateIcon;
    }

    @SubscribeEvent public static void sprites(TextureStitchEvent.Pre event) {
        if (event.getMap() != Minecraft.getMinecraft().getTextureMapBlocks()) return;
        event.getMap().registerSprite(com.hookahmod.client.particle.SoapBubbleParticle.SPRITE);
        var materials = List.of("hookah_aged_gold", "hookah_burgundy_braid", "hookah_ceramic",
                "hookah_coals", "hookah_crystal", "hookah_dark_metal",
                "hookah_dark_wood", "hookah_ember_glow", "hookah_glass",
                "hookah_water");
        for (String material : materials) {
            event.getMap().registerSprite(HookahMod.id("block/luxury_hookah_preview/" + material));
        }
        HookahMod.LOGGER.debug("Registered preview OBJ textures count={}", materials.size());
    }

    @SubscribeEvent public static void bake(ModelBakeEvent event) {
        long start = System.nanoTime();
        HookahMouthpieceRenderer.reload();
        var geometry = new ObjGeometry(LegacyModelResources::open);
        var atlas = Minecraft.getMinecraft().getTextureMapBlocks();
        var sprites = new HashMap<String, TextureAtlasSprite>();
        int baked = 0;
        for (var id : List.copyOf(event.getModelRegistry().getKeys())) {
            if (!id.getNamespace().equals(HookahMod.MOD_ID)) continue;
            var original = event.getModelRegistry().getObject(id);
            String variant = id.getVariant();
            boolean item = variant.equals("inventory");
            if (item && id.getPath().equals("hookah_mouthpiece")) {
                event.getModelRegistry().putObject(id, new BakedModelWrapper<IBakedModel>(original) {
                    @Override public ItemOverrideList getOverrides() { return ItemOverrideList.NONE; }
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
                var sprite = sprites.computeIfAbsent(texture, name -> atlas.getAtlasSprite(name));
                faces.add(LegacyQuad.quad(rotation, sprite, normal, vertices));
            });
            event.getModelRegistry().putObject(id, new CanModels(original, faces, path.startsWith("item/")));
            HookahMod.LOGGER.debug("Baked legacy OBJ id={} layout={} faces={}", id, path, faces.size());
            baked++;
        }
        HookahMod.LOGGER.info("Baked legacy OBJ states={} textures={} durationMs={}", baked, sprites.size(),
                (System.nanoTime() - start) / 1_000_000);
    }

    @Override public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long random) {
        return side == null ? quads : List.of();
    }

    @Override public ItemOverrideList getOverrides() { return ItemOverrideList.NONE; }
    @Override public Pair<? extends IBakedModel, javax.vecmath.Matrix4f> handlePerspective(TransformType view) {
        var transform = originalModel.handlePerspective(view);
        return separateIcon && view == TransformType.GUI ? transform : Pair.of(this, transform.getRight());
    }
}
