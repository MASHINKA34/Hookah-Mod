package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.registry.ModBlocks;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Supplier;

final class ObjModels extends ForwardingBakedModel {
    private final List<BakedQuad> quads;
    private final boolean separateIcon;

    private ObjModels(BakedModel base, List<BakedQuad> quads, boolean separateIcon) {
        super(base);
        this.quads = List.copyOf(quads);
        this.separateIcon = separateIcon;
    }

    static void register() {
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.LUXURY_HOOKAH_PREVIEW.get(), RenderType.translucent());
        ModelLoadingPlugin.register(plugin -> {
            var resources = Minecraft.getInstance().getResourceManager();
            var models = new ObjGeometry(name -> resources.openAsReader(ResourceLocation.parse(name)));
            plugin.modifyModelAfterBake().register((model, context) -> bake(models, model, context));
        });
        HookahMod.LOGGER.debug("Registered Fabric OBJ models for cans and preview hookah");
    }

    private static BakedModel bake(ObjGeometry models, BakedModel base, ModelModifier.AfterBake.Context context) {
        if (base == null || base instanceof ObjModels) return base;
        var top = context.topLevelId();
        boolean item = top != null && ModelResourceLocation.INVENTORY_VARIANT.equals(top.variant());
        var id = item ? top.id() : context.resourceId();
        if (id == null || !HookahMod.MOD_ID.equals(id.getNamespace())) return base;
        String path = (item ? "item/" : "") + id.getPath();
        if (!models.contains(path) && item) path = "block/" + id.getPath();
        if (!models.contains(path)) return base;
        var sprites = new HashMap<String, TextureAtlasSprite>();
        var quads = new ArrayList<BakedQuad>();
        var rotation = context.settings().getRotation().getMatrix();
        models.bake(path, (texture, normal, vertices) -> {
            var sprite = sprites.computeIfAbsent(texture, name -> context.textureGetter().apply(
                    new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.parse(name))));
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
            data[i * 8 + 4] = Float.floatToRawIntBits(sprite.getU(vertices[offset + 3]));
            data[i * 8 + 5] = Float.floatToRawIntBits(sprite.getV(vertices[offset + 4]));
            data[i * 8 + 7] = packed;
        }
        return new BakedQuad(data, -1, Direction.getNearest(direction.x, direction.y, direction.z), sprite, true);
    }

    @Override public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
        return side == null ? quads : List.of();
    }

    @Override public boolean isVanillaAdapter() { return !separateIcon; }

    @Override public void emitItemQuads(ItemStack stack, Supplier<RandomSource> random, RenderContext context) {
        if (separateIcon && context.itemTransformationMode() == ItemDisplayContext.GUI) {
            context.bakedModelConsumer().accept(wrapped);
        } else {
            var emitter = context.getEmitter();
            for (var quad : quads) emitter.fromVanilla(quad.getVertices(), 0).emit();
        }
    }
}
