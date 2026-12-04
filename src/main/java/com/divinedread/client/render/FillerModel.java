package com.divinedread.client.render;

import com.divinedread.DivineDread;
import com.divinedread.entity.FillerEntity;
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

/** Filler: высокий, худой, полностью чёрный. Руки до колен, голова склонена набок. */
@OnlyIn(Dist.CLIENT)
public class FillerModel extends HierarchicalModel<FillerEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(DivineDread.id("filler"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public FillerModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.leftArm = body.getChild("left_arm");
        this.rightArm = body.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-3.0F, 0.0F, -1.5F, 6, 14, 3), PartPose.offset(0.0F, -8.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -8.0F, -3.0F, 6, 8, 6), PartPose.ZERO);
        body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(42, 0).addBox(-1.0F, 0.0F, -1.0F, 2, 20, 2), PartPose.offset(-4.0F, 1.0F, 0.0F));
        body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(42, 0).addBox(-1.0F, 0.0F, -1.0F, 2, 20, 2), PartPose.offset(4.0F, 1.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-1.5F, 0.0F, -1.5F, 3, 18, 3), PartPose.offset(-1.5F, 6.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-1.5F, 0.0F, -1.5F, 3, 18, 3), PartPose.offset(1.5F, 6.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(FillerEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        head.zRot = 0.35F + Mth.sin(ageInTicks * 0.05F) * 0.05F;
        float twitch = (ageInTicks + entity.getId() * 7) % 50.0F;
        if (twitch < 2.0F) {
            head.zRot -= 0.5F;
        }
        // ноги ровно, без разворота, как у обычного шага; ступни не уходят в стороны
        float swing = Mth.cos(limbSwing * 0.6662F) * 0.7F * Math.min(1.0F, limbSwingAmount);
        rightLeg.xRot = swing;
        leftLeg.xRot = -swing;
        // руки болтаются с запаздыванием
        rightArm.xRot = -Mth.cos(limbSwing * 0.6662F - 0.6F) * 0.45F * Math.min(1.0F, limbSwingAmount);
        leftArm.xRot = Mth.cos(limbSwing * 0.6662F - 0.6F) * 0.45F * Math.min(1.0F, limbSwingAmount);
        rightArm.zRot = 0.06F + Mth.sin(ageInTicks * 0.04F) * 0.03F;
        leftArm.zRot = -0.06F - Mth.sin(ageInTicks * 0.04F) * 0.03F;
        body.xRot = 0.08F; // сутулится
    }
}
