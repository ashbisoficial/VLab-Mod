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
