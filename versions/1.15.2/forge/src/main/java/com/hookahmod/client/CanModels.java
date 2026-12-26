package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.model.IBakedModel;
import net.minecraft.client.renderer.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.model.ItemOverrideList;
import net.minecraft.client.renderer.model.ModelResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge 31 lacks the separate perspective loader. Keep both models in the normal resource reload. */
@Mod.EventBusSubscriber(modid = HookahMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CanModels {
    private static final String[] CANS = {"white_monster", "empty_white_monster"};

    private CanModels() {}

    @SubscribeEvent
    public static void register(ModelRegistryEvent event) {
        for (String name : CANS) {
            var icon = HookahMod.id("item/" + name + "_icon");
            ModelLoader.addSpecialModel(icon);
            HookahMod.LOGGER.debug("Registered can icon id={}", icon);
        }
    }

    @SubscribeEvent
    public static void bake(ModelBakeEvent event) {
        var models = event.getModelRegistry();
        for (String name : CANS) {
            var key = new ModelResourceLocation(HookahMod.id(name), "inventory");
            var body = models.get(key);
            var icon = models.get(HookahMod.id("item/" + name + "_icon"));
            if (body == null || icon == null) {
                HookahMod.LOGGER.error("Cannot combine can models id={} body={} icon={}", key, body, icon);
                continue;
            }
            models.put(key, new BakedModelWrapper<IBakedModel>(body) {
                // The OBJ perspective wrapper otherwise resolves back to the body
                // before the game asks for the GUI perspective.
                @Override public ItemOverrideList getOverrides() { return ItemOverrideList.EMPTY; }
                @Override public boolean doesHandlePerspectives() { return true; }

                @Override public IBakedModel handlePerspective(TransformType view, MatrixStack matrices) {
                    return (view == TransformType.GUI ? icon : body).handlePerspective(view, matrices);
                }
            });
            HookahMod.LOGGER.info("Combined can model id={} body={} icon={}", key, body.getClass(), icon.getClass());
        }
    }
}
