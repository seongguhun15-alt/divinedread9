package com.divinedread.client.render;

import com.divinedread.DivineDread;
import com.divinedread.entity.FillerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FillerRenderer extends MobRenderer<FillerEntity, FillerModel> {
    private static final ResourceLocation TEXTURE = DivineDread.id("textures/entity/filler.png");

    public FillerRenderer(EntityRendererProvider.Context context) {
        super(context, new FillerModel(context.bakeLayer(FillerModel.LAYER)), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(FillerEntity entity) {
        return TEXTURE;
    }
}
