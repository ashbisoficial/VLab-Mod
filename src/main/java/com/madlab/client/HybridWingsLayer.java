package com.madlab.client;

import com.madlab.MadLab;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/**
 * Alas que se dibujan sobre cualquier mob híbrido volador. El cliente sabe que
 * lleva alas por la clave de traducción de su nombre (el nombre sí se sincroniza).
 */
public class HybridWingsLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(MadLab.MODID, "hybrid_wings"), "main");
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(MadLab.MODID, "textures/entity/hybrid_wings.png");
    public static final String WINGED_KEY = "madlab.hybrid.winged";

    private final ModelPart leftWing;
    private final ModelPart rightWing;

    public HybridWingsLayer(RenderLayerParent<T, M> parent, ModelPart root) {
        super(parent);
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -0.5F, -4.0F, 12.0F, 1.0F, 8.0F),
                PartPose.offset(1.5F, 0.0F, 0.0F));
        root.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-12.0F, -0.5F, -4.0F, 12.0F, 1.0F, 8.0F),
                PartPose.offset(-1.5F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static boolean isWinged(LivingEntity entity) {
        Component name = entity.getCustomName();
        return name != null && name.getContents() instanceof TranslatableContents tc && WINGED_KEY.equals(tc.getKey());
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, T entity, float limbSwing,
                       float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw,
                       float headPitch) {
        if (!isWinged(entity) || entity.isInvisible()) return;

        float scale = Mth.clamp(entity.getBbWidth() * 1.2F, 0.6F, 3.0F);
        // El origen del modelo está 24 px por encima de los pies; "y" crece hacia abajo.
        float rootY = 24.0F - entity.getBbHeight() * 16.0F * 0.85F;
        float flap = Mth.sin(ageInTicks * 1.4F) * 0.55F;

        leftWing.zRot = -(0.4F + flap);
        rightWing.zRot = 0.4F + flap;

        pose.pushPose();
        pose.translate(0.0F, rootY / 16.0F, 0.0F);
        pose.scale(scale, scale, scale);
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
        leftWing.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
        rightWing.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
