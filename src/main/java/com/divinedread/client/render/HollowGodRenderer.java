package com.divinedread.client.render;

import com.divinedread.DivineDread;
import com.divinedread.entity.HollowGodEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HollowGodRenderer extends MobRenderer<HollowGodEntity, HollowGodModel> {
    private static final ResourceLocation TEXTURE = DivineDread.id("textures/entity/hollow_god.png");
    private static final ResourceLocation GLOW = DivineDread.id("textures/entity/hollow_god_glow.png");
    private static final ResourceLocation EYES = DivineDread.id("textures/entity/hollow_god_eyes.png");
    private static final float SCALE = HollowGodEntity.MODEL_SCALE;

    public HollowGodRenderer(EntityRendererProvider.Context context) {
        super(context, new HollowGodModel(context.bakeLayer(HollowGodModel.LAYER)), 9.0F);
        this.addLayer(new HollowGodGlowLayer(this, GLOW, false));
        this.addLayer(new HollowGodGlowLayer(this, EYES, true));
    }

    @Override
    public ResourceLocation getTextureLocation(HollowGodEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(HollowGodEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    /** Великана видно издалека: проверяем только попадание в поле зрения. */
    @Override
    public boolean shouldRender(HollowGodEntity entity, Frustum frustum, double x, double y, double z) {
        return frustum.isVisible(entity.getBoundingBoxForCulling().inflate(45.0));
    }
}
