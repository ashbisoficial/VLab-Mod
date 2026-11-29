package com.madlab.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.madlab.MadLab;
import com.madlab.entity.HybridEntity;
import com.madlab.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Libro del laboratorio: capítulos con texto, imágenes, íconos y mobs dibujados. Se pagina solo según el tamaño de pantalla. */
public class ManualScreen extends Screen {
    private static final int INK = 0xFF3B2A1A;
    private static final int RED = 0xFF7A1F1F;
    private static final int GOLD = 0xFF8A5A00;

    private abstract static class Elt {
        int h;

        abstract void render(ManualScreen s, GuiGraphics g, int x, int y, int w, int mx, int my);
    }

    private record Placed(Elt e, int y) {}

    private static JsonArray cache;
    private final List<List<Placed>> pages = new ArrayList<>();
    private final List<String> chapterNames = new ArrayList<>();
    private final List<Integer> chapterPage = new ArrayList<>();
    private final Map<String, LivingEntity> entities = new HashMap<>();
    private final List<int[]> tocHits = new ArrayList<>(); // x1,y1,x2,y2,page
    private int spread = 0; // índice de la página izquierda
    private int bx, by, bw, bh, pw, ph, pad = 10;
    private Button prev, next;

    public ManualScreen() {
        super(Component.translatable("item.madlab.manual"));
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new ManualScreen());
    }

    private static JsonArray blocks() {
        if (cache == null) {
            try {
                var res = Minecraft.getInstance().getResourceManager()
                        .getResourceOrThrow(new ResourceLocation(MadLab.MODID, "manual/manual.json"));
                try (var in = new InputStreamReader(res.open(), StandardCharsets.UTF_8)) {
                    cache = JsonParser.parseReader(in).getAsJsonObject().getAsJsonArray("blocks");
                }
            } catch (Exception e) {
                cache = new JsonArray();
            }
        }
        return cache;
    }

    @Override
    protected void init() {
        bw = Math.min(width - 12, 540);
        bh = Math.min(height - 12, 300);
        bx = (width - bw) / 2;
        by = (height - bh) / 2;
        pw = bw / 2 - 2 * pad;
        ph = bh - 2 * pad - 14;
        layout();
        spread = Math.max(0, Math.min(spread, Math.max(0, pages.size() - 1)));
        spread -= spread % 2;
        prev = addRenderableWidget(Button.builder(Component.literal("<"), b -> go(-2))
                .bounds(bx + pad, by + bh - 20, 20, 14).build());
        next = addRenderableWidget(Button.builder(Component.literal(">"), b -> go(2))
                .bounds(bx + bw - pad - 20, by + bh - 20, 20, 14).build());
        updateButtons();
    }

    private void go(int d) {
        spread = Math.max(0, Math.min(spread + d, Math.max(0, pages.size() - 1)));
        spread -= spread % 2;
        updateButtons();
    }

    private void updateButtons() {
        if (prev != null) prev.active = spread > 0;
        if (next != null) next.active = spread + 2 < pages.size();
    }

    // ------------------------------------------------------------------ maquetación
    private int cy;
    private List<Placed> cur;

    private void newPage() {
        cur = new ArrayList<>();
        pages.add(cur);
        cy = 0;
    }

    private void add(Elt e) {
        if (cur == null || (cy + e.h > ph && !cur.isEmpty())) newPage();
        cur.add(new Placed(e, cy));
        cy += e.h;
    }

    private void space(int n) {
        cy += n;
    }

    private List<FormattedCharSequence> wrap(Component c, int width) {
        return font.split(c, Math.max(20, width));
    }

    private static String str(JsonObject o, String k) {
        return o.has(k) ? o.get(k).getAsString() : "";
    }

    private Elt textLine(FormattedCharSequence line, int indent, int color, String lead, int bar) {
        Elt e = new Elt() {
            @Override
            void render(ManualScreen s, GuiGraphics g, int x, int y, int w, int mx, int my) {
                if (bar != 0) {
                    g.fill(x, y - 1, x + w, y + 10, 0x33FFA000);
                    g.fill(x, y - 1, x + 2, y + 10, bar);
                }
                if (!lead.isEmpty()) g.drawString(font, lead, x + (bar != 0 ? 4 : 0), y, color, false);
                g.drawString(font, line, x + indent + (bar != 0 ? 4 : 0), y, color, false);
            }
        };
        e.h = font.lineHeight + 2;
        return e;
    }

    private void layout() {
        pages.clear();
        chapterNames.clear();
        chapterPage.clear();
        cur = null;
        cy = 0;
        JsonArray arr = blocks();
        for (JsonElement je : arr) {
            if (je.getAsJsonObject().get("t").getAsString().equals("chapter")) {
                chapterNames.add(je.getAsJsonObject().get("x").getAsString());
            }
        }
        int lh = font.lineHeight + 2;
        for (JsonElement je : arr) {
            JsonObject o = je.getAsJsonObject();
            String t = o.get("t").getAsString();
            switch (t) {
                case "cover" -> {
                    newPage();
                    space(ph / 5);
                    Elt e = new Elt() {
                        @Override
                        void render(ManualScreen s, GuiGraphics g, int x, int y, int w, int mx, int my) {
                            int yy = y;
                            for (FormattedCharSequence l : wrap(Component.literal(str(o, "x")).withStyle(ChatFormatting.BOLD), w - 8)) {
                                g.drawCenteredString(font, l, x + w / 2, yy, RED);
                                yy += 12;
                            }
                            yy += 8;
                            for (FormattedCharSequence l : wrap(Component.literal(str(o, "sub")), w - 8)) {
                                g.drawCenteredString(font, l, x + w / 2, yy, INK);
                                yy += 11;
                            }
                        }
                    };
                    e.h = ph * 3 / 5;
                    add(e);
                    cur = null;
                }
                case "toc" -> {
                    newPage();
                    Elt title = new Elt() {
                        @Override
                        void render(ManualScreen s, GuiGraphics g, int x, int y, int w, int mx, int my) {
                            g.drawString(font, Component.literal("Índice").withStyle(ChatFormatting.BOLD), x, y, RED, false);
                        }
                    };
                    title.h = 18;
                    add(title);
                    for (int i = 0; i < chapterNames.size(); i++) {
                        final int idx = i;
                        Elt line = new Elt() {
                            @Override
                            void render(ManualScreen s, GuiGraphics g, int x, int y, int w, int mx, int my) {
                                int pg = idx < chapterPage.size() ? chapterPage.get(idx) : 0;
                                boolean hover = mx >= x && mx <= x + w && my >= y - 1 && my <= y + 10;
                                g.drawString(font, chapterNames.get(idx), x, y, hover ? RED : INK, false);
                                String n = String.valueOf(pg + 1);
                                g.drawString(font, n, x + w - font.width(n), y, hover ? RED : INK, false);
                                tocHits.add(new int[]{x, y - 1, x + w, y + 10, pg});
                            }
                        };
                        line.h = lh + 2;
                        add(line);
                    }
                    cur = null;
                }
                case "chapter" -> {
                    newPage();
                    chapterPage.add(pages.size() - 1);
                    Component c = Component.literal(str(o, "x")).withStyle(ChatFormatting.BOLD);
                    List<FormattedCharSequence> ls = wrap(c, pw);
                    Elt e = new Elt() {
                        @Override
                        void render(ManualScreen s, GuiGraphics g, int x, int y, int w, int mx, int my) {
                            int yy = y;
                            for (FormattedCharSequence l : ls) {
                                g.drawString(font, l, x, yy, RED, false);
                                yy += 11;
                            }
                            g.fill(x, yy + 1, x + w, yy + 2, RED);
                        }
                    };
                    e.h = ls.size() * 11 + 8;
                    add(e);
                }
                case "h" -> {
                    List<FormattedCharSequence> ls = wrap(Component.literal(str(o, "x")).withStyle(ChatFormatting.BOLD), pw);
                    if (cur != null && cy + ls.size() * lh + 3 * lh > ph) newPage();
                    space(4);
                    for (FormattedCharSequence l : ls) add(textLine(l, 0, GOLD, "", 0));
                }
                case "p" -> {
                    for (FormattedCharSequence l : wrap(Component.literal(str(o, "x")), pw)) add(textLine(l, 0, INK, "", 0));
                    space(3);
                }
                case "note" -> {
                    space(2);
                    List<FormattedCharSequence> ls = wrap(Component.literal(str(o, "x")), pw - 6);
                    for (FormattedCharSequence l : ls) add(textLine(l, 0, INK, "", 0xFFC87800));
                    space(4);
                }
                case "li", "steps" -> {
                    boolean num = t.equals("steps");
                    int n = 1;
                    for (JsonElement it : o.getAsJsonArray("x")) {
                        String lead = num ? (n++) + "." : "•";
                        int ind = num ? 12 : 8;
                        boolean first = true;
                        for (FormattedCharSequence l : wrap(Component.literal(it.getAsString()), pw - ind)) {
                            add(textLine(l, ind, INK, first ? lead : "", 0));
                            first = false;
                        }
                        space(1);
                    }
                    space(3);
                }
                case "img" -> {
                    int tw = o.get("tw").getAsInt(), th = o.get("th").getAsInt();
                    int dw = pw, dh = th * pw / tw;
                    if (dh > ph - 24) { dh = ph - 24; dw = tw * dh / th; }
                    final int fw = dw, fh = dh;
                    ResourceLocation rl = new ResourceLocation(MadLab.MODID, "textures/gui/manual/" + str(o, "src"));
                    List<FormattedCharSequence> cap = wrap(Component.literal(str(o, "cap")), pw);
                    Elt e = new Elt() {
                        @Override
                        void render(ManualScreen s, GuiGraphics g, int x, int y, int w, int mx, int my) {
                            g.blit(rl, x + (w - fw) / 2, y, fw, fh, 0, 0, tw, th, tw, th);
                            int yy = y + fh + 2;
                            for (FormattedCharSequence l : cap) {
                                g.drawString(font, l, x, yy, 0xFF6B5A44, false);
                                yy += 11;
                            }
                        }
                    };
                    e.h = fh + 4 + cap.size() * 11 + 4;
                    add(e);
                }
                case "items" -> {
                    for (JsonElement it : o.getAsJsonArray("list")) {
                        JsonObject r = it.getAsJsonObject();
                        var item = BuiltInRegistries.ITEM.get(new ResourceLocation(r.get("id").getAsString()));
                        ItemStack stack = new ItemStack(item);
                        List<FormattedCharSequence> ls = wrap(Component.literal(str(r, "x")), pw - 22);
                        Elt e = new Elt() {
                            @Override
                            void render(ManualScreen s, GuiGraphics g, int x, int y, int w, int mx, int my) {
                                g.renderItem(stack, x, y);
                                int yy = y + 1;
                                for (FormattedCharSequence l : ls) {
                                    g.drawString(font, l, x + 22, yy, INK, false);
                                    yy += 11;
                                }
                            }
                        };
                        e.h = Math.max(18, ls.size() * 11 + 3);
                        add(e);
                    }
                }
                case "combo" -> {
                    String id = str(o, "id");
                    String[] parts = str(o, "x").split("\\n");
                    List<FormattedCharSequence> ls = new ArrayList<>();
                    List<Integer> colors = new ArrayList<>();
                    for (int i = 0; i < parts.length; i++) {
                        Component c = Component.literal(parts[i]);
                        if (i == 0) c = ((net.minecraft.network.chat.MutableComponent) c).withStyle(ChatFormatting.BOLD);
                        for (FormattedCharSequence l : wrap(c, pw - 54)) {
                            ls.add(l);
                            colors.add(i == 0 ? RED : INK);
                        }
                    }
                    Elt e = new Elt() {
                        @Override
                        void render(ManualScreen s, GuiGraphics g, int x, int y, int w, int mx, int my) {
                            g.fill(x, y, x + 48, y + h - 4, 0x22000000);
                            LivingEntity le = entity(id);
                            if (le != null) {
                                float eh = Math.max(le.getBbHeight(), 0.3F), ew = Math.max(le.getBbWidth(), 0.3F);
                                int sc = (int) Math.min(34, 34 / Math.max(eh, ew * 0.9F));
                                InventoryScreen.renderEntityInInventoryFollowsMouse(g, x + 24, y + h - 9, Math.max(sc, 4),
                                        -30.0F, -12.0F, le);
                            }
                            int yy = y + 1;
                            for (int i = 0; i < ls.size(); i++) {
                                g.drawString(font, ls.get(i), x + 54, yy, colors.get(i), false);
                                yy += 11;
                            }
                        }
                    };
                    e.h = Math.max(52, ls.size() * 11 + 6);
                    add(e);
                }
                default -> { }
            }
        }
    }

    private LivingEntity entity(String variant) {
        LivingEntity e = entities.get(variant);
        if (e == null && Minecraft.getInstance().level != null && !entities.containsKey(variant)) {
            try {
                HybridEntity h = ModEntities.HYBRID.get().create(Minecraft.getInstance().level);
                if (h != null) h.setVariant(variant);
                e = h;
            } catch (Exception ex) {
                e = null;
            }
            entities.put(variant, e);
        }
        return e;
    }

    // ------------------------------------------------------------------ dibujo
    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        g.fill(bx - 3, by - 3, bx + bw + 3, by + bh + 3, 0xFF4A2F1A);
        g.fill(bx, by, bx + bw / 2, by + bh, 0xFFEFE2BC);
        g.fill(bx + bw / 2, by, bx + bw, by + bh, 0xFFEFE2BC);
        g.fill(bx + bw / 2 - 1, by, bx + bw / 2 + 1, by + bh, 0xFFB89F6A);
        tocHits.clear();
        for (int side = 0; side < 2; side++) {
            int idx = spread + side;
            if (idx >= pages.size()) continue;
            int px = bx + side * (bw / 2) + pad + (side == 0 ? 2 : 4);
            int py = by + pad;
            for (Placed p : pages.get(idx)) {
                p.e().render(this, g, px, py + p.y(), pw, mx, my);
            }
            String n = String.valueOf(idx + 1);
            g.drawString(font, n, side == 0 ? bx + pad + 26 : bx + bw - pad - 26 - font.width(n), by + bh - 17, 0xFF8A7650, false);
        }
        super.render(g, mx, my, pt);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int[] h : tocHits) {
            if (mx >= h[0] && mx <= h[2] && my >= h[1] && my <= h[3]) {
                spread = h[4] - (h[4] % 2);
                updateButtons();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 263) { go(-2); return true; }   // izquierda
        if (key == 262) { go(2); return true; }    // derecha
        return super.keyPressed(key, scan, mods);
    }
}
