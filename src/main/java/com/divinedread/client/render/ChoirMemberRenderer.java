package com.divinedread.client.render;

import com.divinedread.DivineDread;
import com.divinedread.entity.ChoirMemberEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChoirMemberRenderer extends MobRenderer<ChoirMemberEntity, ChoirMemberModel> {
    private static final ResourceLocation[] TEXTURES = {
            DivineDread.id("textures/entity/choir_member_0.png"),
            DivineDread.id("textures/entity/choir_member_1.png"),
            DivineDread.id("textures/entity/choir_member_2.png")};

    public ChoirMemberRenderer(EntityRendererProvider.Context context) {
        super(context, new ChoirMemberModel(context.bakeLayer(ChoirMemberModel.LAYER)), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(ChoirMemberEntity entity) {
        return TEXTURES[Math.floorMod(entity.getId(), TEXTURES.length)];
    }
}
