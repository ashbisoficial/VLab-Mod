package com.madlab.client;

import com.madlab.block.ContainmentChamberBlock;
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
    /** Interior de la cápsula: 3 de ancho y 5 de alto (en bloques). */
    private static final float INNER_WIDTH = 2.6F;
    private static final float INNER_HEIGHT = 4.6F;

    public ChamberRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ContainmentChamberBlockEntity chamber, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (!chamber.getBlockState().getValue(ContainmentChamberBlock.FILLED)) return;
        Entity entity = chamber.getRenderEntity();
        if (entity == null || chamber.getLevel() == null) return;

        float width = Math.max(entity.getBbWidth(), 0.1F);
        float height = Math.max(entity.getBbHeight(), 0.1F);
        boolean small = chamber instanceof com.madlab.blockentity.OutputCapsuleBlockEntity;
        float innerW = small ? 0.75F : INNER_WIDTH;
        float innerH = small ? 0.8F : INNER_HEIGHT;
        float scale = Math.min(1.0F, Math.min(innerW / width, innerH / height));
        float spin = (chamber.getLevel().getGameTime() + partialTick) * 2.0F;

        pose.pushPose();
        pose.translate(0.5, small ? 0.15 : 1.0, 0.5);
        pose.scale(scale, scale, scale);
        pose.mulPose(Axis.YP.rotationDegrees(spin));
        Minecraft.getInstance().getEntityRenderDispatcher()
                .render(entity, 0.0, 0.0, 0.0, 0.0F, partialTick, pose, buffer, packedLight);
        pose.popPose();
    }
}
