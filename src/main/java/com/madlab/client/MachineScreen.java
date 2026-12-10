package com.madlab.client;

import com.madlab.network.MachineActionPacket;
import com.madlab.network.MadLabNet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Pantalla de las máquinas del laboratorio: sujeto a la izquierda, datos a la derecha, botones abajo. */
public class MachineScreen extends Screen {
    private static final int W = 280;
    private static final int H = 190;

    private final String kind;
    private final BlockPos pos;
    private final CompoundTag data;
    private final List<Component> lines = new ArrayList<>();
    private LivingEntity entity;
    private int left, top;
    private boolean stain = true;
    private boolean zoom = false;

    private MachineScreen(String kind, BlockPos pos, CompoundTag data) {
        super(Component.translatable("screen.madlab." + kind.toLowerCase()));
        this.kind = kind;
        this.pos = pos;
        this.data = data;
        ListTag l = data.getList("Lines", Tag.TAG_STRING);
        for (int i = 0; i < l.size(); i++) {
            Component c = Component.Serializer.fromJson(l.getString(i));
            if (c != null) lines.add(c);
        }
        if (data.contains("Mob") && Minecraft.getInstance().level != null) {
            Entity e = EntityType.create(data.getCompound("Mob"), Minecraft.getInstance().level).orElse(null);
            if (e instanceof LivingEntity le) entity = le;
        }
    }

    /** Abre la pantalla, o la refresca si ya está abierta (para conservar tinción y zoom). */
    public static void open(String kind, BlockPos pos, CompoundTag data) {
        Minecraft mc = Minecraft.getInstance();
        MachineScreen s = new MachineScreen(kind, pos, data);
        if (mc.screen instanceof MachineScreen old && old.kind.equals(kind)) {
            s.stain = old.stain;
            s.zoom = old.zoom;
        }
        mc.setScreen(s);
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        int by = top + H - 26;
        switch (kind) {
            case "MUTATOR" -> {
                Button b = addRenderableWidget(Button.builder(Component.translatable("button.madlab.mutate"),
                        x -> MadLabNet.CHANNEL.sendToServer(new MachineActionPacket(pos, MachineActionPacket.MUTATE)))
                        .bounds(left + 150, by, 90, 20).build());
                b.active = data.getInt("Mutations") < 3 && data.contains("Mob");
            }
            case "CLONER" -> addRenderableWidget(Button.builder(Component.translatable("button.madlab.clone"),
                    x -> MadLabNet.CHANNEL.sendToServer(new MachineActionPacket(pos, MachineActionPacket.CLONE)))
                    .bounds(left + 150, by, 90, 20).build());
            case "ANALYZER" -> addRenderableWidget(Button.builder(Component.translatable("button.madlab.report"), x -> {
                var p = Minecraft.getInstance().player;
                if (p != null) {
                    p.sendSystemMessage(getTitle());
                    lines.forEach(p::sendSystemMessage);
                }
            }).bounds(left + 150, by, 90, 20).build());
            case "MICROSCOPE" -> {
                addRenderableWidget(Button.builder(Component.translatable("button.madlab.stain"), x -> stain = !stain)
                        .bounds(left + 150, by, 60, 20).build());
                addRenderableWidget(Button.builder(Component.translatable("button.madlab.zoom"), x -> zoom = !zoom)
                        .bounds(left + 214, by, 50, 20).build());
            }
            default -> {}
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), x -> onClose())
                .bounds(left + 10, by, 60, 20).build());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        g.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF0B1620);
        g.fill(left, top, left + W, top + H, 0xFF1B2B3A);
        g.fill(left, top, left + W, top + 18, 0xFF24465E);
        g.drawString(font, getTitle(), left + 8, top + 5, 0xFFE8F6FF, false);
        g.fill(left + 8, top + 24, left + 138, top + H - 34, 0xFF08121A);
        if (kind.equals("MICROSCOPE")) {
            renderLens(g, left + 73, top + 24 + (H - 58) / 2);
        } else if (entity != null) {
            float h = Math.max(entity.getBbHeight(), 0.3F), w = Math.max(entity.getBbWidth(), 0.3F);
            int scale = (int) Math.min(70, 80 / Math.max(h, w * 0.9F));
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, left + 73, top + H - 52, scale,
                    (left + 73) - mx, (top + 60) - my, entity);
        } else {
            renderHelix(g, left + 73, top + 24 + (H - 58) / 2);
        }
        Component name = Component.Serializer.fromJson(data.getString("Name"));
        int ty = top + 26;
        if (name != null) {
            g.drawString(font, name, left + 148, ty, 0xFFFFD866, false);
            ty += 14;
        }
        if (kind.equals("MICROSCOPE")) {
            int inf = data.getInt("Infected");
            g.drawString(font, Component.translatable("scan.madlab.cells_ok", 100 - inf), left + 148, ty, 0xFF8FE3A0, false);
            g.drawString(font, Component.translatable("scan.madlab.cells_bad", inf), left + 148, ty + 12, 0xFFE06060, false);
            g.drawString(font, Component.translatable("scan.madlab.virus", data.getString("Virus")), left + 148, ty + 24, 0xFFC8D6E0, false);
            ty += 40;
        }
        if (!kind.equals("MICROSCOPE")) { // el microscopio solo habla de células; las estadísticas son del analizador
            for (Component c : lines) {
                g.drawString(font, c, left + 148, ty, 0xFFC8D6E0, false);
                ty += 12;
            }
        }
        super.render(g, mx, my, pt);
    }

    private static void disc(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int hw = (int) Math.sqrt((double) r * r - (double) dy * dy);
            g.fill(cx - hw, cy + dy, cx + hw + 1, cy + dy + 1, color);
        }
    }

    /** Doble hélice animada para muestras sin cuerpo (jugadores). */
    private void renderHelix(GuiGraphics g, int cx, int cy) {
        long t = Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime();
        for (int i = -48; i <= 48; i += 4) {
            double a = i * 0.14 + t * 0.12;
            int x1 = cx + (int) (Math.sin(a) * 26);
            int x2 = cx - (int) (Math.sin(a) * 26);
            g.fill(Math.min(x1, x2), cy + i, Math.max(x1, x2), cy + i + 1, 0x4466CCFF);
            disc(g, x1, cy + i, 3, Math.cos(a) > 0 ? 0xFF55DDFF : 0xFF2A7A99);
            disc(g, x2, cy + i, 3, Math.cos(a) > 0 ? 0xFFFF7A9A : 0xFF9A3A55);
        }
    }

    /** Campo del microscopio: células sanas (rosadas) e infectadas (verdes con manchas). */
    private void renderLens(GuiGraphics g, int cx, int cy) {
        int R = 52;
        disc(g, cx, cy, R + 2, 0xFF3A4650);
        disc(g, cx, cy, R, 0xFFD9E6EE);
        long t = Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime();
        Random r = new Random(data.getLong("Seed"));
        int n = zoom ? 8 : 22;
        int infected = Math.round(n * data.getInt("Infected") / 100.0F);
        double scale = zoom ? 2.0 : 1.0;
        for (int i = 0; i < n; i++) {
            double ang = r.nextDouble() * Math.PI * 2;
            double rad = Math.sqrt(r.nextDouble()) * (R - 12);
            double ph = r.nextDouble() * 6.28;
            int cr = (int) ((6 + r.nextInt(4)) * scale);
            int x = cx + (int) (Math.cos(ang) * rad + Math.sin(t * 0.05 + ph) * 3);
            int y = cy + (int) (Math.sin(ang) * rad + Math.cos(t * 0.04 + ph) * 3);
            boolean bad = i < infected;
            int body = bad ? (stain ? 0xFF3FAA3F : 0xFFB8C9A0) : (stain ? 0xFFE08AA8 : 0xFFE8C8CE);
            disc(g, x, y, cr, bad ? 0xFF2E6E2E : 0xFFB05A78);
            disc(g, x, y, cr - 1, body);
            disc(g, x, y, Math.max(2, cr / 3), bad ? 0xFF1E4A1E : 0xFF7A2E4A);
            if (bad) {
                for (int k = 0; k < 4; k++) {
                    double a2 = k * 1.57 + t * 0.03 + ph;
                    disc(g, x + (int) (Math.cos(a2) * cr * 0.6), y + (int) (Math.sin(a2) * cr * 0.6), 1,
                            stain ? 0xFFCCFF33 : 0xFF557733);
                }
            }
        }
        g.drawString(font, zoom ? "x400" : "x100", cx - R + 4, cy + R - 12, 0xFF334455, false);
    }
}
