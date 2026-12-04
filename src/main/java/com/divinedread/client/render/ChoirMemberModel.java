package com.divinedread.client.render;

import com.divinedread.DivineDread;
import com.divinedread.entity.ChoirMemberEntity;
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

/** Безликий певчий: ряса, лицо замазано белым квадратом. В хороводе руки раскинуты и держатся за соседей. */
@OnlyIn(Dist.CLIENT)
public class ChoirMemberModel extends HierarchicalModel<ChoirMemberEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(DivineDread.id("choir_member"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public ChoirMemberModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8), PartPose.ZERO);
        head.addOrReplaceChild("censor", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.5F, -4.5F, -0.5F, 9, 9, 1), PartPose.offset(0.0F, -4.0F, -4.6F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4)
                .texOffs(0, 32).addBox(-4.5F, 10.0F, -2.5F, 9, 8, 5), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(40, 16).addBox(-1.5F, -2.0F, -1.5F, 3, 12, 3), PartPose.offset(-5.5F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(52, 16).addBox(-1.5F, -2.0F, -1.5F, 3, 12, 3), PartPose.offset(5.5F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(32, 32).addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4), PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(48, 32).addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4), PartPose.offset(2.0F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(ChoirMemberEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        if (entity.isStaring()) {
            // все разом замерли и смотрят
            head.zRot = 0.12F;
            rightArm.zRot = 0.05F;
            leftArm.zRot = -0.05F;
            return;
        }
        float t = ageInTicks * 0.35F + entity.getId();
        // руки раскинуты в стороны - держатся за соседей
        rightArm.zRot = 1.25F + Mth.sin(t) * 0.06F;
        leftArm.zRot = -1.25F - Mth.sin(t) * 0.06F;
        rightArm.xRot = -0.25F;
        leftArm.xRot = -0.25F;
        // приставной шаг по кругу
        rightLeg.zRot = Mth.sin(t) * 0.22F;
        leftLeg.zRot = -Mth.sin(t) * 0.22F;
        float bob = Math.abs(Mth.cos(t)) * 0.8F;
        body.y -= bob;
        head.y -= bob;
        rightArm.y -= bob;
        leftArm.y -= bob;
        head.zRot = Mth.sin(t * 0.5F) * 0.15F;
    }
}
