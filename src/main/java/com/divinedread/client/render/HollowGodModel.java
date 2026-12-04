package com.divinedread.client.render;

import com.divinedread.DivineDread;
import com.divinedread.entity.HollowGodEntity;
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
 * Модель Пустого Бога по скриншоту: длинные тонкие ноги, широкий торс в мху и крови,
 * руки до колен, белый куб вместо головы, цепи от плеч к земле.
 * Единицы модели в 3 раза меньше блочных: рендерер масштабирует x3, итоговый рост ~13 блоков.
 * Ноги стоят на y = 24 (стандарт для мобов).
 */
@OnlyIn(Dist.CLIENT)
public class HollowGodModel extends HierarchicalModel<HollowGodEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(DivineDread.id("hollow_god"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftForearm;
    private final ModelPart rightForearm;
    private final ModelPart leftChain;
    private final ModelPart rightChain;
    private final ModelPart leftBackChain;
    private final ModelPart rightBackChain;

    public HollowGodModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftForearm = leftArm.getChild("left_forearm");
        this.rightForearm = rightArm.getChild("right_forearm");
        this.leftChain = root.getChild("left_chain");
        this.rightChain = root.getChild("right_chain");
        this.leftBackChain = root.getChild("left_back_chain");
        this.rightBackChain = root.getChild("right_back_chain");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, 0.0F, -2.5F, 5, 34, 5), PartPose.offset(4.0F, -10.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-2.5F, 0.0F, -2.5F, 5, 34, 5), PartPose.offset(-4.0F, -10.0F, 0.0F));

        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-8.0F, 0.0F, -3.5F, 16, 24, 7)
                .texOffs(180, 0).addBox(-10.0F, -1.0F, -4.0F, 20, 5, 8)
                .texOffs(86, 0).addBox(-6.0F, 21.0F, -3.0F, 12, 4, 6),
                PartPose.offset(0.0F, -34.0F, 0.0F));

        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(96, 10).addBox(-1.5F, -2.0F, -1.5F, 3, 2, 3)
                .texOffs(128, 0).addBox(-5.0F, -12.0F, -5.0F, 10, 10, 10)
                .texOffs(168, 0).addBox(-4.0F, -17.0F, -3.0F, 2, 5, 2),
                PartPose.offset(0.0F, -35.0F, 0.0F));

        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-2.5F, -1.0F, -2.5F, 5, 20, 5), PartPose.offset(-10.5F, -33.0F, 0.0F));
        PartDefinition rightForearm = rightArm.addOrReplaceChild("right_forearm", CubeListBuilder.create()
                .texOffs(20, 40).addBox(-2.0F, 0.0F, -2.0F, 4, 18, 4)
                .texOffs(36, 40).addBox(-2.5F, 18.0F, -2.5F, 5, 4, 5)
                .texOffs(56, 40).addBox(-2.0F, 22.0F, -2.0F, 1, 4, 1)
                .texOffs(56, 40).addBox(1.0F, 22.0F, -2.0F, 1, 5, 1)
                .texOffs(56, 40).addBox(-0.5F, 22.0F, 1.0F, 1, 3, 1),
                PartPose.offset(0.0F, 19.0F, 0.0F));
        rightForearm.addOrReplaceChild("right_arm_chain", CubeListBuilder.create()
                .texOffs(128, 20).addBox(-0.5F, 0.0F, -0.5F, 1, 16, 1), PartPose.offset(-2.5F, 4.0F, 0.0F));

        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 66).addBox(-2.5F, -1.0F, -2.5F, 5, 20, 5), PartPose.offset(10.5F, -33.0F, 0.0F));
        PartDefinition leftForearm = leftArm.addOrReplaceChild("left_forearm", CubeListBuilder.create()
                .texOffs(20, 66).addBox(-2.0F, 0.0F, -2.0F, 4, 18, 4)
                .texOffs(36, 66).addBox(-2.5F, 18.0F, -2.5F, 5, 4, 5)
                .texOffs(56, 66).addBox(1.0F, 22.0F, -2.0F, 1, 4, 1)
                .texOffs(56, 66).addBox(-2.0F, 22.0F, -2.0F, 1, 5, 1)
                .texOffs(56, 66).addBox(-0.5F, 22.0F, 1.0F, 1, 3, 1),
                PartPose.offset(0.0F, 19.0F, 0.0F));
        leftForearm.addOrReplaceChild("left_arm_chain", CubeListBuilder.create()
                .texOffs(132, 20).addBox(-0.5F, 0.0F, -0.5F, 1, 16, 1), PartPose.offset(2.5F, 6.0F, 0.0F));

        // Цепи от плеч вниз и в стороны, как на скриншоте
        root.addOrReplaceChild("left_chain", CubeListBuilder.create()
                .texOffs(120, 20).addBox(-0.5F, 0.0F, -0.5F, 1, 60, 1),
                PartPose.offsetAndRotation(10.0F, -33.0F, -1.0F, 0.0F, 0.0F, -0.36F));
        root.addOrReplaceChild("right_chain", CubeListBuilder.create()
                .texOffs(124, 20).addBox(-0.5F, 0.0F, -0.5F, 1, 60, 1),
                PartPose.offsetAndRotation(-10.0F, -33.0F, -1.0F, 0.0F, 0.0F, 0.36F));
        root.addOrReplaceChild("left_back_chain", CubeListBuilder.create()
                .texOffs(136, 20).addBox(-0.5F, 0.0F, -0.5F, 1, 60, 1),
                PartPose.offsetAndRotation(6.0F, -32.0F, 3.0F, 0.42F, 0.0F, -0.12F));
        root.addOrReplaceChild("right_back_chain", CubeListBuilder.create()
                .texOffs(140, 20).addBox(-0.5F, 0.0F, -0.5F, 1, 60, 1),
                PartPose.offsetAndRotation(-6.0F, -32.0F, 3.0F, 0.42F, 0.0F, 0.12F));

        return LayerDefinition.create(mesh, 256, 128);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(HollowGodEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        // Голова смотрит на игрока, чуть склонена набок
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        head.zRot = 0.14F;

        // Поза покоя: руки висят чуть врозь, предплечья согнуты вперёд
        rightArm.zRot = 0.07F;
        leftArm.zRot = -0.07F;
        rightForearm.xRot = -0.22F;
        leftForearm.xRot = -0.18F;

        float sway = Mth.sin(ageInTicks * 0.05F);
        leftChain.zRot += sway * 0.015F;
        rightChain.zRot -= sway * 0.015F;
        leftBackChain.xRot += sway * 0.02F;
        rightBackChain.xRot -= sway * 0.02F;

        if (entity.isHunting()) {
            float step = ageInTicks * 0.2F;
            float swing = Mth.cos(step);
            leftLeg.xRot = swing * 0.5F;
            rightLeg.xRot = -swing * 0.5F;
            leftArm.xRot = -swing * 0.35F;
            rightArm.xRot = swing * 0.35F;
            leftForearm.xRot -= 0.25F + Math.max(0.0F, swing) * 0.3F;
            rightForearm.xRot -= 0.25F + Math.max(0.0F, -swing) * 0.3F;
            body.zRot = Mth.sin(step) * 0.04F;
            body.xRot = 0.08F;
            head.xRot += 0.1F;
        } else {
            // Почти неподвижен. Только дыхание.
            body.xRot = Mth.sin(ageInTicks * 0.04F) * 0.01F;
        }
    }
}
