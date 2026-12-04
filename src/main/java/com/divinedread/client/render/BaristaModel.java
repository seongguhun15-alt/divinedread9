package com.divinedread.client.render;

import com.divinedread.DivineDread;
import com.divinedread.entity.BaristaEntity;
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

/**
 * Бариста: вытянутый Стив в фартуке. Голова свёрнута набок на длинной шее, левая рука выгнута в локте назад,
 * правое колено выгнуто не в ту сторону, ступня развёрнута. Хромает, волоча правую ногу.
 */
@OnlyIn(Dist.CLIENT)
public class BaristaModel extends HierarchicalModel<BaristaEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(DivineDread.id("barista"), "main");
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart leftForearm;
    private final ModelPart rightArm;
    private final ModelPart rightForearm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart rightShin;

    public BaristaModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = body.getChild("neck").getChild("head");
        this.leftArm = body.getChild("left_arm");
        this.leftForearm = leftArm.getChild("left_forearm");
        this.rightArm = body.getChild("right_arm");
        this.rightForearm = rightArm.getChild("right_forearm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.rightShin = rightLeg.getChild("right_shin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-2.0F, 0.0F, -2.0F, 4, 9, 4), PartPose.offset(2.0F, 6.0F, 0.0F));
        leftLeg.addOrReplaceChild("left_shin", CubeListBuilder.create()
                .texOffs(0, 49).addBox(-2.0F, 0.0F, -2.0F, 4, 9, 4), PartPose.offset(0.0F, 9.0F, 0.0F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(16, 36).addBox(-2.0F, 0.0F, -2.0F, 4, 9, 4), PartPose.offset(-2.0F, 6.0F, 0.0F));
        rightLeg.addOrReplaceChild("right_shin", CubeListBuilder.create()
                .texOffs(16, 49).addBox(-2.0F, 0.0F, -2.0F, 4, 9, 4), PartPose.offset(0.0F, 9.0F, 0.0F));

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-4.0F, -16.0F, -2.0F, 8, 16, 4), PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-1.0F, -4.0F, -1.0F, 2, 4, 2), PartPose.offset(0.0F, -16.0F, 0.0F));
        neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8), PartPose.offset(0.0F, -4.0F, 0.0F));
        PartDefinition leftArm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(40, 16).addBox(-2.0F, -2.0F, -2.0F, 4, 9, 4), PartPose.offset(6.0F, -14.0F, 0.0F));
        leftArm.addOrReplaceChild("left_forearm", CubeListBuilder.create()
                .texOffs(40, 29).addBox(-2.0F, 0.0F, -2.0F, 4, 9, 4), PartPose.offset(0.0F, 7.0F, 0.0F));
        PartDefinition rightArm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-2.0F, -2.0F, -2.0F, 4, 9, 4), PartPose.offset(-6.0F, -14.0F, 0.0F));
        PartDefinition rightForearm = rightArm.addOrReplaceChild("right_forearm", CubeListBuilder.create()
                .texOffs(40, 42).addBox(-2.0F, 0.0F, -2.0F, 4, 9, 4), PartPose.offset(0.0F, 7.0F, 0.0F));
        // звоночек в руке, как у портье
        rightForearm.addOrReplaceChild("bell", CubeListBuilder.create()
                .texOffs(32, 6).addBox(-1.5F, 0.0F, -1.5F, 3, 2, 3)
                .texOffs(44, 6).addBox(-0.5F, -1.0F, -0.5F, 1, 1, 1), PartPose.offset(0.0F, 10.0F, -1.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(BaristaEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        float amt = Math.min(1.0F, limbSwingAmount);
        float c = Mth.cos(limbSwing * 0.5F);

        // голова свёрнута почти на бок, подёргивается
        head.zRot = 1.35F + Mth.sin(ageInTicks * 0.07F) * 0.05F;
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.6F;
        head.xRot = headPitch * Mth.DEG_TO_RAD * 0.6F;
        if ((ageInTicks + entity.getId() * 9) % 60 < 2) {
            head.zRot -= 0.5F;
        }

        // левая рука: локоть выгнут назад
        leftArm.xRot = 0.3F + c * 0.3F * amt;
        leftArm.zRot = -0.25F;
        leftForearm.xRot = 1.5F;
        // правая рука вывернута наружу, кисть болтается
        rightArm.zRot = 0.7F;
        rightArm.yRot = -0.6F;
        rightForearm.zRot = -1.1F + Mth.sin(ageInTicks * 0.2F) * 0.1F;

        if (entity.isRushing()) {
            // бежит: вывернутые ноги молотят, звоночек поднят над головой, тело наклонено вперёд
            float r = Mth.cos(ageInTicks * 0.9F);
            leftLeg.xRot = r * 1.1F;
            rightLeg.xRot = -r * 1.0F;
            rightLeg.yRot = 0.9F;
            rightShin.xRot = -0.75F;
            body.xRot = 0.55F;
            body.zRot = Mth.sin(ageInTicks * 0.9F) * 0.12F;
            rightArm.xRot = -2.9F;
            rightArm.zRot = 0.3F;
            rightForearm.zRot = 0.0F;
            leftArm.xRot = 0.8F + r * 0.6F;
            head.zRot = 1.1F + Mth.sin(ageInTicks * 1.7F) * 0.25F;
            return;
        }
        // хромота: левая нога шагает, правая волочится, колено выгнуто назад
        leftLeg.xRot = c * 0.8F * amt;
        rightLeg.xRot = -0.25F - c * 0.15F * amt;
        rightLeg.yRot = 0.9F; // ступня развёрнута
        rightShin.xRot = -0.75F;
        body.zRot = (0.15F + Math.max(0.0F, c) * 0.25F) * amt + 0.05F;
        body.xRot = 0.18F;
        body.y += Math.abs(Mth.sin(limbSwing * 0.5F)) * 1.4F * amt;
    }
}
