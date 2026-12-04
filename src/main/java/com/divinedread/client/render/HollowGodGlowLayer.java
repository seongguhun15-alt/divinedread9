package com.divinedread.client.render;

import com.divinedread.entity.HollowGodEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Светящийся слой: белая голова видна в темноте, красные глаза - только на охоте. */
@OnlyIn(Dist.CLIENT)
public class HollowGodGlowLayer extends RenderLayer<HollowGodEntity, HollowGodModel> {
    private final RenderType renderType;
    private final boolean huntingOnly;

    public HollowGodGlowLayer(RenderLayerParent<HollowGodEntity, HollowGodModel> parent, ResourceLocation texture,
                              boolean huntingOnly) {
        super(parent);
        this.renderType = RenderType.eyes(texture);
        this.huntingOnly = huntingOnly;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, HollowGodEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (huntingOnly && !entity.isHunting() && entity.getPhase() != HollowGodEntity.PHASE_REVEAL) {
            return;
        }
        this.getParentModel().renderToBuffer(poseStack, buffers.getBuffer(renderType), 15728640,
                OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
