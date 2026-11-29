package com.madlab.client;

import com.madlab.blockentity.ContainmentChamberBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.entity.Entity;

/** Dibuja el mob guardado dentro del tubo de cristal, girando lentamente. */
public class ChamberRenderer implements BlockEntityRenderer<ContainmentChamberBlockEntity> {
    /** Alto/ancho útil del interior del tubo, en bloques. */
    private static final float INNER_SIZE = 0.65F;

    public ChamberRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ContainmentChamberBlockEntity chamber, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Entity entity = chamber.getRenderEntity();
        if (entity == null || chamber.getLevel() == null) return;

        float largest = Math.max(Math.max(entity.getBbWidth(), entity.getBbHeight()), 0.1F);
        float scale = Math.min(1.0F, INNER_SIZE / largest);
        float spin = (chamber.getLevel().getGameTime() + partialTick) * 2.0F;

        pose.pushPose();
        pose.translate(0.5, 0.15, 0.5);
        pose.scale(scale, scale, scale);
        pose.mulPose(Axis.YP.rotationDegrees(spin));
        Minecraft.getInstance().getEntityRenderDispatcher()
                .render(entity, 0.0, 0.0, 0.0, 0.0F, partialTick, pose, buffer, packedLight);
        pose.popPose();
    }
}
