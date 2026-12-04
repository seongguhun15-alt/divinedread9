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

    private final ModelPart skirt;

    public ChoirMemberModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.leftArm = body.getChild("left_arm");
        this.rightArm = body.getChild("right_arm");
        this.skirt = root.getChild("skirt");
        this.leftLeg = skirt;
        this.rightLeg = skirt;
    }

    /** Певчий в рясе до земли: капюшон, белый стихарь, рукава с кистями, ног не видно. Рост ~2.1 блока. */
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-4.0F, -12.0F, -2.0F, 8, 12, 4), PartPose.offset(0.0F, 10.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8)
                .texOffs(32, 0).addBox(-4.5F, -9.0F, -3.9F, 9, 10, 9), PartPose.offset(0.0F, -12.0F, 0.0F));
        head.addOrReplaceChild("censor", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-4.5F, -4.5F, -0.5F, 9, 9, 1), PartPose.offset(0.0F, -4.0F, -4.6F));
        body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(56, 20).addBox(-1.5F, -1.0F, -1.5F, 3, 11, 3)
                .texOffs(80, 20).addBox(-1.0F, 10.0F, -1.0F, 2, 2, 2), PartPose.offset(-5.5F, -11.0F, 0.0F));
        body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(68, 20).addBox(-1.5F, -1.0F, -1.5F, 3, 11, 3)
                .texOffs(80, 20).addBox(-1.0F, 10.0F, -1.0F, 2, 2, 2), PartPose.offset(5.5F, -11.0F, 0.0F));
        root.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(24, 20).addBox(-5.0F, 0.0F, -3.0F, 10, 14, 6), PartPose.offset(0.0F, 10.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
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
            head.zRot = 0.12F;
            rightArm.zRot = 0.08F;
            leftArm.zRot = -0.08F;
            return;
        }
        float t = ageInTicks * 0.3F + entity.getId();
        // руки раскинуты в стороны - держатся за соседей
        rightArm.zRot = 1.2F + Mth.sin(t) * 0.05F;
        leftArm.zRot = -1.2F - Mth.sin(t) * 0.05F;
        rightArm.xRot = -0.2F;
        leftArm.xRot = -0.2F;
        // подол качается от приставного шага
        skirt.zRot = Mth.sin(t) * 0.07F;
        skirt.xRot = Mth.cos(t * 0.5F) * 0.03F;
        float bob = Math.abs(Mth.cos(t)) * 0.6F;
        body.y -= bob;
        body.zRot = Mth.sin(t) * 0.04F;
        head.zRot = Mth.sin(t * 0.5F) * 0.12F;
    }
}
