package com.madlab.entity;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Modelos de los híbridos (exportados del preview). Cada variante es una lista de caras
 * con su textura; se leen del JSON incluido en el jar, así sirven para cliente y servidor.
 */
public final class HybridModels {
    private static final org.slf4j.Logger LOGGER = LogUtils.getLogger();

    /** c(3) h(3) R(9) cara(1) rect(4) espejo(1) alfa(1) */
    public record Face(String tex, float[] d) {}

    public record Variant(String id, String name, String a, String b, boolean useful, float scale,
                          float bw, float bd, float bh, Face[] faces) {
        public float width() { return Math.max(0.5F, Math.min(9.0F, Math.max(bw, bd) * 0.6F * scale / 16.0F)); }
        public float height() { return Math.max(0.5F, bh * scale / 16.0F); }
    }

    private static Map<String, Variant> byId = Map.of();
    private static Map<String, Variant> byPair = Map.of();
    private static Map<String, int[]> texSize = Map.of();
    private static boolean loaded;

    private HybridModels() {}

    private static synchronized void load() {
        if (loaded) return;
        loaded = true;
        try (Reader r = new InputStreamReader(
                HybridModels.class.getResourceAsStream("/assets/madlab/hybrid_models.json"), StandardCharsets.UTF_8)) {
            JsonObject root = new Gson().fromJson(r, JsonObject.class);
            Map<String, int[]> sizes = new HashMap<>();
            for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("textures").entrySet()) {
                JsonArray a = e.getValue().getAsJsonArray();
                sizes.put(e.getKey(), new int[]{a.get(0).getAsInt(), a.get(1).getAsInt()});
            }
            Map<String, Variant> ids = new HashMap<>();
            Map<String, Variant> pairs = new HashMap<>();
            for (JsonElement ve : root.getAsJsonArray("variants")) {
                JsonObject o = ve.getAsJsonObject();
                JsonArray fa = o.getAsJsonArray("faces");
                Face[] faces = new Face[fa.size()];
                for (int i = 0; i < faces.length; i++) {
                    JsonArray f = fa.get(i).getAsJsonArray();
                    float[] d = new float[f.size() - 1];
                    for (int k = 0; k < d.length; k++) d[k] = f.get(k + 1).getAsFloat();
                    faces[i] = new Face(f.get(0).getAsString(), d);
                }
                Variant v = new Variant(o.get("id").getAsString(), o.get("name").getAsString(),
                        o.get("a").getAsString(), o.get("b").getAsString(),
                        "u".equals(o.get("type").getAsString()), o.get("scale").getAsFloat(),
                        o.get("bw").getAsFloat(), o.get("bd").getAsFloat(), o.get("bh").getAsFloat(), faces);
                ids.put(v.id(), v);
                pairs.put(pairKey(v.a(), v.b()), v);
            }
            texSize = sizes;
            byId = ids;
            byPair = pairs;
            LOGGER.info("VLab: {} modelos de hibridos cargados", ids.size());
        } catch (Exception e) {
            LOGGER.error("VLab: no se pudieron cargar los modelos de hibridos", e);
        }
    }

    public static String pairKey(String a, String b) {
        return a.compareTo(b) <= 0 ? a + "|" + b : b + "|" + a;
    }

    @Nullable
    public static Variant byId(String id) {
        load();
        return id == null || id.isEmpty() ? null : byId.get(id);
    }

    @Nullable
    public static Variant forPair(ResourceLocation a, ResourceLocation b) {
        load();
        return byPair.get(pairKey(a.toString(), b.toString()));
    }

    public static int[] textureSize(String tex) {
        load();
        return texSize.getOrDefault(tex, new int[]{64, 32});
    }
}
