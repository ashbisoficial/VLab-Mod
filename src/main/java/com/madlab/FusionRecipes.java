package com.madlab;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

/**
 * Recetas de fusión definidas por datapack: data/<namespace>/fusion_recipes/*.json
 *
 * {
 *   "a": "minecraft:creeper",
 *   "b": "minecraft:cow",
 *   "useful": "minecraft:mooshroom",
 *   "hostile": "minecraft:ravager"
 * }
 *
 * El orden de a/b no importa. Se recargan con /reload.
 */
@Mod.EventBusSubscriber(modid = MadLab.MODID)
public class FusionRecipes extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().create();

    public record Recipe(ResourceLocation useful, ResourceLocation hostile) {}

    private static volatile Map<String, Recipe> recipes = Map.of();

    public FusionRecipes() {
        super(GSON, "fusion_recipes");
    }

    @Nullable
    public static Recipe find(ResourceLocation a, ResourceLocation b) {
        return recipes.get(key(a, b));
    }

    private static String key(ResourceLocation a, ResourceLocation b) {
        String sa = a.toString();
        String sb = b.toString();
        return sa.compareTo(sb) <= 0 ? sa + "|" + sb : sb + "|" + sa;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        Map<String, Recipe> loaded = new HashMap<>();
        for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet()) {
            try {
                JsonObject obj = GsonHelper.convertToJsonObject(entry.getValue(), "fusion recipe");
                ResourceLocation a = new ResourceLocation(GsonHelper.getAsString(obj, "a"));
                ResourceLocation b = new ResourceLocation(GsonHelper.getAsString(obj, "b"));
                ResourceLocation useful = new ResourceLocation(GsonHelper.getAsString(obj, "useful"));
                ResourceLocation hostile = new ResourceLocation(GsonHelper.getAsString(obj, "hostile"));
                loaded.put(key(a, b), new Recipe(useful, hostile));
            } catch (Exception e) {
                LOGGER.error("Receta de fusion invalida {}: {}", entry.getKey(), e.getMessage());
            }
        }
        recipes = loaded;
        LOGGER.info("VLab: {} recetas de fusion cargadas", loaded.size());
    }

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new FusionRecipes());
    }
}
