package com.madlab.block;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/** Tamaño (ancho X, alto Y, fondo Z en bloques) y formas de un decorado multibloque. Datos en big_shapes.json. */
public final class BigDecorSpec {
    private static JsonObject ALL;

    private static synchronized JsonObject all() {
        if (ALL == null) {
            try (var in = BigDecorSpec.class.getResourceAsStream("/assets/madlab/big_shapes.json")) {
                ALL = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            } catch (Exception e) {
                throw new IllegalStateException("No se pudo leer big_shapes.json", e);
            }
        }
        return ALL;
    }

    public static boolean has(String name) {
        return all().has(name);
    }

    public static Set<String> names() {
        return all().keySet();
    }

    public final String name;
    public final int w, h, d;
    private final JsonObject cells;
    private final VoxelShape[][] shapes;

    public BigDecorSpec(String name) {
        this.name = name;
        JsonObject o = all().getAsJsonObject(name);
        JsonArray size = o.getAsJsonArray("size");
        w = size.get(0).getAsInt();
        h = size.get(1).getAsInt();
        d = size.get(2).getAsInt();
        cells = o.getAsJsonObject("cells");
        shapes = new VoxelShape[w * h * d][];
    }

    public int count() {
        return w * h * d;
    }

    public static int rotIndex(Direction f) {
        return switch (f) {
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        };
    }

    /** Desplazamiento (en bloques) de la celda respecto al controlador, para el frente dado. */
    public BlockPos offsetOf(int cell, Direction facing) {
        int i = cell % w;
        int k = (cell / w) % d;
        int j = cell / (w * d);
        return switch (rotIndex(facing)) {
            case 1 -> new BlockPos(-k, j, i);
            case 2 -> new BlockPos(-i, j, -k);
            case 3 -> new BlockPos(k, j, -i);
            default -> new BlockPos(i, j, k);
        };
    }

    public synchronized VoxelShape shape(int cell, Direction facing) {
        if (cell < 0 || cell >= shapes.length) return Shapes.block();
        if (shapes[cell] == null) {
            JsonArray arr = cells.getAsJsonArray(Integer.toString(cell));
            double[][] cur = new double[arr.size()][6];
            for (int n = 0; n < arr.size(); n++) {
                JsonArray b = arr.get(n).getAsJsonArray();
                for (int a = 0; a < 6; a++) cur[n][a] = b.get(a).getAsDouble();
            }
            VoxelShape[] out = new VoxelShape[4];
            for (int r = 0; r < 4; r++) {
                VoxelShape s = Shapes.empty();
                for (double[] b : cur) s = Shapes.or(s, Block.box(b[0], b[1], b[2], b[3], b[4], b[5]));
                out[r] = s;
                for (int n = 0; n < cur.length; n++) {
                    double[] b = cur[n];
                    cur[n] = new double[]{16 - b[5], b[1], b[0], 16 - b[2], b[4], b[3]};
                }
            }
            shapes[cell] = out;
        }
        return shapes[cell][rotIndex(facing)];
    }
}
