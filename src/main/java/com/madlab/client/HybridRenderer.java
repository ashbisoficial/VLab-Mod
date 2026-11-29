package com.madlab.client;

import com.madlab.entity.HybridEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.WeakHashMap;

/** Dibuja los dos mobs padres fusionados en un solo cuerpo: el mayor de base y el otro sobre él. */
public class HybridRenderer extends EntityRenderer<HybridEntity> {
    private static final ResourceLocation UNUSED = new ResourceLocation("textures/entity/pig/pig.png");
    private final Map<HybridEntity, Entity[]> dummies = new WeakHashMap<>();

    public HybridRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(HybridEntity entity) {
        return UNUSED;
    }

    @Override
    public void render(HybridEntity e, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        com.madlab.entity.HybridModels.Variant variant = e.variant();
        if (variant != null) {
            renderVariant(e, variant, partialTick, pose, buffer, light);
            super.render(e, yaw, partialTick, pose, buffer, light);
            return;
        }
        Entity[] parts = dummies.get(e);
        EntityType<?> ta = e.parentA();
        EntityType<?> tb = e.parentB();
        if (parts == null || parts[0].getType() != ta || parts[1].getType() != tb) {
            parts = new Entity[]{ta.create(e.level()), tb.create(e.level())};
            dummies.put(e, parts);
        }
        if (parts[0] != null && parts[1] != null) {
            boolean aBig = parts[0].getBbHeight() * parts[0].getBbWidth() >= parts[1].getBbHeight() * parts[1].getBbWidth();
            Entity body = aBig ? parts[0] : parts[1];
            Entity rider = aBig ? parts[1] : parts[0];

            draw(e, body, yaw, partialTick, pose, buffer, light, 0.0, 0.0, 1.0F);
            float s = 0.65F;
            draw(e, rider, yaw, partialTick, pose, buffer, light, 0.0,
                    body.getBbHeight() * 0.55, s);
        }
        super.render(e, yaw, partialTick, pose, buffer, light);
    }

    private static final float[][][] FACE = {
        {{1,1,-1},{-1,1,-1},{-1,-1,-1},{1,-1,-1}, {0,0,-1}},
        {{1,1,1},{1,1,-1},{1,-1,-1},{1,-1,1}, {1,0,0}},
        {{-1,1,1},{1,1,1},{1,-1,1},{-1,-1,1}, {0,0,1}},
        {{-1,1,-1},{-1,1,1},{-1,-1,1},{-1,-1,-1}, {-1,0,0}},
        {{1,1,1},{-1,1,1},{-1,1,-1},{1,1,-1}, {0,1,0}},
        {{1,-1,1},{-1,-1,1},{-1,-1,-1},{1,-1,-1}, {0,-1,0}}
    };

    private void renderVariant(HybridEntity e, com.madlab.entity.HybridModels.Variant v, float pt,
                               PoseStack pose, MultiBufferSource buffer, int light) {
        pose.pushPose();
        float body = net.minecraft.util.Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-body));
        if (e.deathTime > 0) {
            float f = net.minecraft.util.Mth.sqrt((e.deathTime + pt - 1.0F) / 20.0F * 1.6F);
            pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(Math.min(f, 1.0F) * 90.0F));
        }
        float s = v.scale() / 16.0F;
        pose.scale(s, s, s);
        float age = e.tickCount + pt;
        float limbPos = e.walkAnimation.position(pt);
        float limbAmt = Math.min(1.0F, e.walkAnimation.speed(pt) * 1.6F);
        float headYaw = net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(
                net.minecraft.util.Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - body), -50.0F, 50.0F) * ((float) Math.PI / 180F);
        float headPitch = net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.lerp(pt, e.xRotO, e.getXRot()), -40.0F, 40.0F)
                * ((float) Math.PI / 180F);
        boolean flying = !e.onGround();
        if (e.isNoGravity()) {
            pose.translate(0.0, Math.sin(age * 0.12) * 1.2, 0.0);
        }
        if (e.isAggressive() && "loboesqueleto".equals(v.id())) { // se alza sobre las patas traseras
            float bd = v.bd() * 0.5F;
            pose.translate(0.0, 0.0, -bd);
            pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-58.0F));
            pose.translate(0.0, 0.0, bd);
        }
        com.mojang.blaze3d.vertex.PoseStack.Pose last = pose.last();
        org.joml.Matrix4f mat = last.pose();
        org.joml.Matrix3f nrm = last.normal();
        int overlay = net.minecraft.client.renderer.entity.LivingEntityRenderer.getOverlayCoords(e, 0.0F);
        float[] out = new float[3];
        for (com.madlab.entity.HybridModels.Face face : v.faces()) {
            float[] d = face.d();
            int[] ts = com.madlab.entity.HybridModels.textureSize(face.tex());
            ResourceLocation tex = new ResourceLocation("madlab", "textures/entity/hybrid/" + face.tex() + ".png");
            float alpha = d[21];
            com.mojang.blaze3d.vertex.VertexConsumer vc = buffer.getBuffer(alpha < 0.99F
                    ? net.minecraft.client.renderer.RenderType.entityTranslucent(tex)
                    : net.minecraft.client.renderer.RenderType.entityCutoutNoCull(tex));
            int f = (int) d[15];
            float u0 = d[16] / ts[0], u1 = (d[16] + d[18]) / ts[0];
            float v0 = d[17] / ts[1], v1 = (d[17] + d[19]) / ts[1];
            if (d[20] > 0.5F) { float t = u0; u0 = u1; u1 = t; }
            float[] us = {u0, u1, u1, u0};
            float[] vs = {v0, v0, v1, v1};
            float[][] fc = FACE[f];
            float nx = d[6]*fc[4][0] + d[7]*fc[4][1] + d[8]*fc[4][2];
            float ny = d[9]*fc[4][0] + d[10]*fc[4][1] + d[11]*fc[4][2];
            float nz = d[12]*fc[4][0] + d[13]*fc[4][1] + d[14]*fc[4][2];
            int a255 = Math.round(alpha * 255.0F);

            // animación por grupo: 1 cabeza, 2 pata vertical, 3 ala, 4 cola, 7 pata horizontal
            int g = d.length > 22 ? (int) d[22] : 0;
            float ang = 0.0F;
            int axis = -1; // 0=x 1=y 2=z
            boolean second = d.length > 26 && d[26] > 0.5F;
            if (g == 2) {
                axis = 0;
                ang = (float) Math.cos(limbPos * 0.6662F + (second ? Math.PI : 0.0)) * 1.1F * limbAmt;
            } else if (g == 7) {
                axis = 1;
                ang = (float) Math.sin(limbPos * 0.9F + (second ? Math.PI : 0.0)) * 0.45F * limbAmt;
            } else if (g == 3) {
                axis = 2;
                float amp = flying ? 0.7F : 0.12F;
                ang = (float) Math.sin(age * 1.1F) * amp * (second ? 1.0F : -1.0F);
            } else if (g == 8) { // varillas del Blaze: giran alrededor del cuerpo
                axis = 1;
                ang = age * 0.14F;
            } else if (g == 4) {
                axis = 1;
                ang = (float) Math.sin(age * 0.25F) * (0.2F + 0.4F * limbAmt);
            }
            float ca = 1.0F, sa = 0.0F, ch = 1.0F, sh = 0.0F, cp = 1.0F, sp = 0.0F;
            if (g == 1) {
                ch = (float) Math.cos(headYaw); sh = (float) Math.sin(headYaw);
                cp = (float) Math.cos(headPitch); sp = (float) Math.sin(headPitch);
            } else if (axis >= 0) {
                ca = (float) Math.cos(ang); sa = (float) Math.sin(ang);
            }
            float px = d.length > 25 ? d[23] : 0, py = d.length > 25 ? d[24] : 0, pz = d.length > 25 ? d[25] : 0;
            if (g == 1 || axis >= 0) { // gira la normal igual que los vértices
                rot(out, nx, ny, nz, 0, 0, 0, g, axis, ca, sa, ch, sh, cp, sp);
                nx = out[0]; ny = out[1]; nz = out[2];
            }
            for (int k = 0; k < 4; k++) {
                float lx = fc[k][0] * d[3], ly = fc[k][1] * d[4], lz = fc[k][2] * d[5];
                float x = d[0] + d[6]*lx + d[7]*ly + d[8]*lz;
                float y = d[1] + d[9]*lx + d[10]*ly + d[11]*lz;
                float z = d[2] + d[12]*lx + d[13]*ly + d[14]*lz;
                if (g == 1 || axis >= 0) {
                    rot(out, x, y, z, px, py, pz, g, axis, ca, sa, ch, sh, cp, sp);
                    x = out[0]; y = out[1]; z = out[2];
                }
                vc.vertex(mat, x, y, z).color(255, 255, 255, a255).uv(us[k], vs[k])
                        .overlayCoords(overlay).uv2(light).normal(nrm, nx, ny, nz).endVertex();
            }
        }
        pose.popPose();
    }

    /** Rota el punto (x,y,z) alrededor del pivote: cabeza = guiñada y cabeceo; resto = un eje. */
    private static void rot(float[] o, float x, float y, float z, float px, float py, float pz,
                            int g, int axis, float ca, float sa, float ch, float sh, float cp, float sp) {
        float dx = x - px, dy = y - py, dz = z - pz;
        if (g == 1) {
            float x1 = dx * ch + dz * sh, z1 = -dx * sh + dz * ch;          // guiñada (eje y)
            float y2 = dy * cp - z1 * sp, z2 = dy * sp + z1 * cp;           // cabeceo (eje x)
            o[0] = px + x1; o[1] = py + y2; o[2] = pz + z2;
        } else if (axis == 0) {
            o[0] = x; o[1] = py + dy * ca - dz * sa; o[2] = pz + dy * sa + dz * ca;
        } else if (axis == 1) {
            o[0] = px + dx * ca + dz * sa; o[1] = y; o[2] = pz - dx * sa + dz * ca;
        } else {
            o[0] = px + dx * ca - dy * sa; o[1] = py + dx * sa + dy * ca; o[2] = z;
        }
    }

    private void draw(HybridEntity e, Entity part, float yaw, float pt, PoseStack pose,
                      MultiBufferSource buffer, int light, double dx, double dy, float scale) {
        part.setPos(e.getX(), e.getY(), e.getZ());
        part.xo = e.xo; part.yo = e.yo; part.zo = e.zo;
        part.xOld = e.xOld; part.yOld = e.yOld; part.zOld = e.zOld;
        part.setYRot(e.getYRot()); part.yRotO = e.yRotO;
        part.setXRot(e.getXRot()); part.xRotO = e.xRotO;
        part.tickCount = e.tickCount;
        part.setOnGround(e.onGround());
        if (part instanceof LivingEntity living) {
            living.yBodyRot = e.yBodyRot; living.yBodyRotO = e.yBodyRotO;
            living.yHeadRot = e.yHeadRot; living.yHeadRotO = e.yHeadRotO;
            living.walkAnimation.update(e.walkAnimation.speed(pt), 0.4F);
            living.hurtTime = e.hurtTime;
            living.deathTime = e.deathTime;
        }
        pose.pushPose();
        pose.translate(dx, dy, 0.0);
        pose.scale(scale, scale, scale);
        Minecraft.getInstance().getEntityRenderDispatcher().render(part, 0.0, 0.0, 0.0, yaw, pt, pose, buffer, light);
        pose.popPose();
    }
}
