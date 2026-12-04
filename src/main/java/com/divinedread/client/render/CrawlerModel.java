package com.divinedread.client.render;

import com.divinedread.DivineDread;
import com.divinedread.entity.CrawlerEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Ползун: человек на четвереньках, голова свёрнута набок, длинные руки. */
@OnlyIn(Dist.CLIENT)
public class CrawlerModel extends HierarchicalModel<CrawlerEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(DivineDread.id("crawler"), "main");
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public CrawlerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -2.0F, -7.0F, 6, 4, 14), PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, -0.08F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-3.0F, -3.0F, -6.0F, 6, 6, 6), PartPose.offset(0.0F, 12.0F, -7.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-1.0F, 0.0F, -1.0F, 2, 13, 2), PartPose.offset(-3.5F, 12.0F, -5.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-1.0F, 0.0F, -1.0F, 2, 13, 2), PartPose.offset(3.5F, 12.0F, -5.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(8, 20).addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2), PartPose.offset(-3.0F, 13.0F, 6.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(8, 20).addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2), PartPose.offset(3.0F, 13.0F, 6.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(CrawlerEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.5F;
        head.xRot = headPitch * Mth.DEG_TO_RAD * 0.5F;
        head.zRot = 1.1F; // голова свёрнута набок
        if ((ageInTicks + entity.getId() * 5) % 40 < 2) {
            head.zRot += 0.6F;
        }
        float s = Mth.cos(limbSwing * 0.9F) * 0.7F * limbSwingAmount;
        rightArm.xRot = -0.35F + s;
        leftArm.xRot = -0.35F - s;
        rightLeg.xRot = 0.45F - s;
        leftLeg.xRot = 0.45F + s;
        rightArm.zRot = 0.25F;
        leftArm.zRot = -0.25F;
    }
}
