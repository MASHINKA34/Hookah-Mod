package com.hookahmod.mixin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.hookahmod.HookahMod;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.LinkedHashMap;
import java.util.Map;

// Fabric API 0.44 does not evaluate load_conditions. Read just the two
// conditions emitted by our recipe converter, and only for our namespace.
@Mixin(RecipeManager.class)
abstract class RecipeConditionsMixin {
    @ModifyVariable(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Map<ResourceLocation, JsonElement> hookahmod$filterRecipes(Map<ResourceLocation, JsonElement> recipes) {
        long start = System.nanoTime();
        HookahMod.LOGGER.debug("Checking optional Hookahs recipes total={}", recipes.size());
        var available = new LinkedHashMap<>(recipes);
        for (var entry : recipes.entrySet()) {
            var id = entry.getKey();
            if (!HookahMod.MOD_ID.equals(id.getNamespace()) || !entry.getValue().isJsonObject()) continue;
            JsonObject recipe = entry.getValue().getAsJsonObject();
            if (!recipe.has("fabric:load_conditions")) continue;
            for (var rule : GsonHelper.getAsJsonArray(recipe, "fabric:load_conditions")) {
                if (!hookahmod$matches(GsonHelper.convertToJsonObject(rule, "condition"))) {
                    HookahMod.LOGGER.debug("Skipping optional recipe id={} unmet={}", id, rule);
                    available.remove(id);
                    break;
                }
            }
        }
        HookahMod.LOGGER.info("Evaluated optional Hookahs recipes skipped={} durationMs={}",
                recipes.size() - available.size(), (System.nanoTime() - start) / 1_000_000);
        return available;
    }

    @Unique
    private static boolean hookahmod$matches(JsonObject rule) {
        String kind = GsonHelper.getAsString(rule, "condition");
        if ("fabric:not".equals(kind)) return !hookahmod$matches(GsonHelper.getAsJsonObject(rule, "value"));
        if (!"fabric:all_mods_loaded".equals(kind)) {
            HookahMod.LOGGER.warn("Unsupported Hookahs recipe condition type={}", kind);
            return false;
        }
        for (var mod : GsonHelper.getAsJsonArray(rule, "values")) {
            if (!FabricLoader.getInstance().isModLoaded(GsonHelper.convertToString(mod, "mod id"))) return false;
        }
        return true;
    }
}
