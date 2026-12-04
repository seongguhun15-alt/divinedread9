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
 * Пустой Бог по референсу: длинные тонкие ноги с коленями, торс в мху и крови, горб,
 * руки до колен с когтями, голова с лицом, замазанным белым квадратом, рог слева,
 * цепи-растяжки от плеч к земле, цепи на запястьях и за спиной. Все цепи из звеньев и качаются.
 *
 * Единицы модели: рендерер масштабирует x25, рост ~147 блоков (около 20 деревьев).
 * Раскладка UV совпадает с tools/generate_hollow_god.py (UV_LAYOUT).
 */
@OnlyIn(Dist.CLIENT)
public class HollowGodModel extends HierarchicalModel<HollowGodEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(DivineDread.id("hollow_god"), "main");

    static final int TETHER_SEGMENTS = 7;
    static final int WRIST_SEGMENTS = 6;
    static final int BACK_SEGMENTS = 6;

    private final ModelPart root;
    private final ModelPart hips;
    private final ModelPart torso;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart censor;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftForearm;
    private final ModelPart rightForearm;
    private final ModelPart leftHand;
    private final ModelPart rightHand;
    private final ModelPart leftFingers;
    private final ModelPart rightFingers;
    private final ModelPart leftThigh;
    private final ModelPart rightThigh;
    private final ModelPart leftShin;
    private final ModelPart rightShin;
    private final ModelPart[] leftTether = new ModelPart[TETHER_SEGMENTS];
    private final ModelPart[] rightTether = new ModelPart[TETHER_SEGMENTS];
    private final ModelPart[] leftWrist = new ModelPart[WRIST_SEGMENTS];
    private final ModelPart[] rightWrist = new ModelPart[WRIST_SEGMENTS];
    private final ModelPart[] leftBack = new ModelPart[BACK_SEGMENTS];
    private final ModelPart[] rightBack = new ModelPart[BACK_SEGMENTS];

    public HollowGodModel(ModelPart root) {
        this.root = root;
        this.hips = root.getChild("hips");
        this.torso = hips.getChild("torso");
        this.neck = torso.getChild("neck");
        this.head = neck.getChild("head");
        this.jaw = head.getChild("jaw");
        this.censor = head.getChild("censor");
        this.leftArm = torso.getChild("left_arm");
        this.rightArm = torso.getChild("right_arm");
        this.leftForearm = leftArm.getChild("left_forearm");
        this.rightForearm = rightArm.getChild("right_forearm");
        this.leftHand = leftForearm.getChild("left_hand");
        this.rightHand = rightForearm.getChild("right_hand");
        this.leftFingers = leftHand.getChild("left_fingers");
        this.rightFingers = rightHand.getChild("right_fingers");
        this.leftThigh = root.getChild("left_thigh");
        this.rightThigh = root.getChild("right_thigh");
        this.leftShin = leftThigh.getChild("left_shin");
        this.rightShin = rightThigh.getChild("right_shin");
        collect(torso, "left_tether", leftTether);
        collect(torso, "right_tether", rightTether);
        collect(leftForearm, "left_wrist_chain", leftWrist);
        collect(rightForearm, "right_wrist_chain", rightWrist);
        collect(torso, "left_back_chain", leftBack);
        collect(torso, "right_back_chain", rightBack);
    }

    private static void collect(ModelPart parent, String name, ModelPart[] out) {
        ModelPart part = parent.getChild(name + "_0");
        out[0] = part;
        for (int i = 1; i < out.length; i++) {
            part = part.getChild(name + "_" + i);
            out[i] = part;
        }
    }

    /** Цепь из звеньев: каждое следующее - дочернее к предыдущему, поэтому волна идёт по всей цепи. */
    private static void chain(PartDefinition parent, String name, int u, int v, int length, int segments,
                              PartPose firstPose) {
        PartDefinition part = parent.addOrReplaceChild(name + "_0", CubeListBuilder.create()
                .texOffs(u, v).addBox(-0.5F, 0.0F, -0.5F, 1, length, 1), firstPose);
        for (int i = 1; i < segments; i++) {
            part = part.addOrReplaceChild(name + "_" + i, CubeListBuilder.create()
                    .texOffs(u, v).addBox(-0.5F, 0.0F, -0.5F, 1, length, 1), PartPose.offset(0.0F, length, 0.0F));
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // ---------------- ноги
        PartDefinition leftThigh = root.addOrReplaceChild("left_thigh", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-2.5F, 0.0F, -2.5F, 5, 24, 5), PartPose.offset(4.5F, -26.0F, 0.0F));
        leftThigh.addOrReplaceChild("left_shin", CubeListBuilder.create()
                .texOffs(128, 0).addBox(-2.0F, 0.0F, -2.0F, 4, 22, 4)
                .texOffs(58, 55).addBox(-2.5F, 22.0F, -4.0F, 5, 4, 6), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition rightThigh = root.addOrReplaceChild("right_thigh", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-2.5F, 0.0F, -2.5F, 5, 24, 5), PartPose.offset(-4.5F, -26.0F, 0.0F));
        rightThigh.addOrReplaceChild("right_shin", CubeListBuilder.create()
                .texOffs(144, 0).addBox(-2.0F, 0.0F, -2.0F, 4, 22, 4)
                .texOffs(80, 55).addBox(-2.5F, 22.0F, -4.0F, 5, 4, 6), PartPose.offset(0.0F, 24.0F, 0.0F));

        // ---------------- торс
        PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create(), PartPose.offset(0.0F, -26.0F, 0.0F));
        PartDefinition torso = hips.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(158, 30).addBox(-6.0F, -8.0F, -3.5F, 12, 8, 7)
                .texOffs(160, 0).addBox(-9.0F, -24.0F, -4.5F, 18, 16, 9)
                .texOffs(0, 70).addBox(-7.5F, -21.0F, -5.2F, 15, 1, 1)
                .texOffs(0, 70).addBox(-7.5F, -17.0F, -5.2F, 15, 1, 1)
                .texOffs(0, 70).addBox(-7.5F, -13.0F, -5.2F, 15, 1, 1)
                .texOffs(90, 30).addBox(-12.0F, -28.0F, -5.0F, 24, 6, 10)
                .texOffs(196, 30).addBox(-7.0F, -27.0F, 2.0F, 14, 10, 5), PartPose.ZERO);

        // ---------------- шея и голова
        PartDefinition neck = torso.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(114, 55).addBox(-2.0F, -5.0F, -2.0F, 4, 5, 4), PartPose.offset(0.0F, -28.0F, -1.0F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-7.0F, -11.0F, -7.0F, 14, 11, 14)
                .texOffs(102, 55).addBox(-6.0F, -17.0F, -3.0F, 3, 7, 3)
                .texOffs(226, 55).addBox(-6.5F, -20.0F, -2.5F, 2, 4, 2), PartPose.offset(0.0F, -5.0F, 0.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 55).addBox(-6.5F, 0.0F, -11.0F, 13, 3, 12), PartPose.offset(0.0F, 0.0F, 4.0F));
        head.addOrReplaceChild("censor", CubeListBuilder.create()
                .texOffs(56, 30).addBox(-8.0F, -8.0F, -0.5F, 16, 16, 1), PartPose.offset(0.0F, -5.5F, -7.6F));

        // ---------------- руки
        PartDefinition rightArm = torso.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-3.0F, -2.0F, -3.0F, 6, 24, 6), PartPose.offset(-12.5F, -26.0F, 0.0F));
        PartDefinition rightForearm = rightArm.addOrReplaceChild("right_forearm", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-2.5F, 0.0F, -2.5F, 5, 22, 5)
                .texOffs(154, 55).addBox(-3.0F, 16.0F, -3.0F, 6, 3, 6), PartPose.offset(0.0F, 22.0F, 0.0F));
        PartDefinition rightHand = rightForearm.addOrReplaceChild("right_hand", CubeListBuilder.create()
                .texOffs(198, 55).addBox(-3.0F, 0.0F, -2.0F, 6, 5, 4)
                .texOffs(234, 55).addBox(2.5F, 1.0F, -2.5F, 1, 5, 1), PartPose.offset(0.0F, 22.0F, 0.0F));
        rightHand.addOrReplaceChild("right_fingers", fingers(), PartPose.offset(0.0F, 5.0F, 0.0F));
        chain(rightForearm, "right_wrist_chain", 222, 55, 6, WRIST_SEGMENTS, PartPose.offset(-3.0F, 18.0F, 0.0F));

        PartDefinition leftArm = torso.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -2.0F, -3.0F, 6, 24, 6), PartPose.offset(12.5F, -26.0F, 0.0F));
        PartDefinition leftForearm = leftArm.addOrReplaceChild("left_forearm", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-2.5F, 0.0F, -2.5F, 5, 22, 5)
                .texOffs(130, 55).addBox(-3.0F, 16.0F, -3.0F, 6, 3, 6), PartPose.offset(0.0F, 22.0F, 0.0F));
        PartDefinition leftHand = leftForearm.addOrReplaceChild("left_hand", CubeListBuilder.create()
                .texOffs(178, 55).addBox(-3.0F, 0.0F, -2.0F, 6, 5, 4)
                .texOffs(234, 55).addBox(-3.5F, 1.0F, -2.5F, 1, 5, 1), PartPose.offset(0.0F, 22.0F, 0.0F));
        leftHand.addOrReplaceChild("left_fingers", fingers(), PartPose.offset(0.0F, 5.0F, 0.0F));
        chain(leftForearm, "left_wrist_chain", 222, 55, 6, WRIST_SEGMENTS, PartPose.offset(3.0F, 18.0F, 0.0F));

        // ---------------- цепи-растяжки и цепи за спиной
        chain(torso, "left_tether", 50, 55, 12, TETHER_SEGMENTS,
                PartPose.offsetAndRotation(11.0F, -28.0F, -2.0F, 0.0F, 0.0F, -0.42F));
        chain(torso, "right_tether", 50, 55, 12, TETHER_SEGMENTS,
                PartPose.offsetAndRotation(-11.0F, -28.0F, -2.0F, 0.0F, 0.0F, 0.42F));
        chain(torso, "left_back_chain", 54, 55, 10, BACK_SEGMENTS,
                PartPose.offsetAndRotation(5.0F, -22.0F, 6.5F, 0.35F, 0.0F, -0.05F));
        chain(torso, "right_back_chain", 54, 55, 10, BACK_SEGMENTS,
                PartPose.offsetAndRotation(-5.0F, -22.0F, 6.5F, 0.35F, 0.0F, 0.05F));

        return LayerDefinition.create(mesh, 256, 128);
    }

    private static CubeListBuilder fingers() {
        CubeListBuilder builder = CubeListBuilder.create();
        for (float x : new float[]{-2.25F, -0.75F, 0.75F, 2.25F}) {
            builder.texOffs(218, 55).addBox(x - 0.5F, 0.0F, -1.5F, 1, 8, 1);
        }
        return builder;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(HollowGodEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float walk = entity.walkBlend(ageInTicks - entity.tickCount);
        float reveal = entity.revealProgress(ageInTicks - entity.tickCount);
        float phase = ageInTicks * 0.11F;

        // ---------------- дыхание и покой
        float breath = Mth.sin(ageInTicks * 0.045F);
        torso.xRot = 0.04F + breath * 0.015F;
        hips.y += breath * 0.2F;
        rightArm.zRot = 0.06F;
        leftArm.zRot = -0.06F;
        rightForearm.xRot = -0.18F;
        leftForearm.xRot = -0.14F;
        rightFingers.xRot = 0.35F + Mth.sin(ageInTicks * 0.07F) * 0.08F;
        leftFingers.xRot = 0.3F + Mth.sin(ageInTicks * 0.06F + 1.0F) * 0.08F;

        // ---------------- голова: смотрит на игрока, наклонена, иногда дёргается
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD * 0.85F;
        neck.xRot = headPitch * Mth.DEG_TO_RAD * 0.15F;
        head.zRot = 0.16F + Mth.sin(ageInTicks * 0.02F) * 0.04F;
        float twitchCycle = (ageInTicks + entity.getId() * 13) % 70.0F;
        if (twitchCycle < 3.0F) {
            head.zRot += 0.28F * Mth.sin(twitchCycle * 3.1F);
            head.yRot += 0.12F * Mth.sin(twitchCycle * 4.0F);
        }

        // ---------------- ходьба: длинные шаги, колени, тяжёлые руки, раскачка
        if (walk > 0.0F) {
            float s = Mth.sin(phase);
            float c = Mth.cos(phase);
            leftThigh.xRot = -s * 0.42F * walk;
            rightThigh.xRot = s * 0.42F * walk;
            leftShin.xRot = Math.max(0.0F, Mth.sin(phase - 1.2F)) * 0.75F * walk;
            rightShin.xRot = Math.max(0.0F, -Mth.sin(phase - 1.2F)) * 0.75F * walk;
            hips.y += Math.abs(c) * -1.2F * walk;
            hips.zRot = s * 0.035F * walk;
            torso.xRot += 0.1F * walk;
            torso.yRot = s * 0.06F * walk;
            rightArm.xRot = -s * 0.32F * walk;
            leftArm.xRot = s * 0.32F * walk;
            rightForearm.xRot -= Math.max(0.0F, -Mth.sin(phase - 0.8F)) * 0.35F * walk;
            leftForearm.xRot -= Math.max(0.0F, Mth.sin(phase - 0.8F)) * 0.35F * walk;
            head.zRot -= hips.zRot; // голова держится ровно и смотрит на цель
        }

        // ---------------- цепи: волна по звеньям, сильнее при ходьбе
        float sway = 0.035F + 0.09F * walk;
        for (int i = 0; i < TETHER_SEGMENTS; i++) {
            float k = (i + 1) / (float) TETHER_SEGMENTS;
            float w = Mth.sin(ageInTicks * 0.06F - i * 0.55F);
            leftTether[i].zRot += w * sway * 0.5F * k;
            rightTether[i].zRot -= Mth.sin(ageInTicks * 0.06F - i * 0.55F + 1.3F) * sway * 0.5F * k;
            leftTether[i].xRot += Mth.cos(ageInTicks * 0.05F - i * 0.5F) * sway * 0.4F * k;
            rightTether[i].xRot += Mth.cos(ageInTicks * 0.05F - i * 0.5F + 0.7F) * sway * 0.4F * k;
            if (i > 0) {
                // провисание: растяжка изгибается дугой
                leftTether[i].zRot += 0.035F;
                rightTether[i].zRot -= 0.035F;
            }
        }
        for (int i = 0; i < WRIST_SEGMENTS; i++) {
            float lag = i * 0.6F;
            float swing = (0.06F + 0.22F * walk) * (0.6F + i * 0.15F);
            leftWrist[i].xRot += Mth.sin(phase - lag) * swing;
            rightWrist[i].xRot += Mth.sin(phase - lag + 3.1F) * swing;
            leftWrist[i].zRot += Mth.cos(ageInTicks * 0.07F - lag) * 0.05F;
            rightWrist[i].zRot += Mth.cos(ageInTicks * 0.07F - lag + 1.0F) * 0.05F;
            if (i == 0) {
                // нижняя цепь висит отвесно, компенсируя наклон предплечья
                leftWrist[i].xRot -= leftForearm.xRot + leftArm.xRot;
                rightWrist[i].xRot -= rightForearm.xRot + rightArm.xRot;
            }
        }
        for (int i = 0; i < BACK_SEGMENTS; i++) {
            float lag = i * 0.5F;
            leftBack[i].xRot += Mth.sin(ageInTicks * 0.05F - lag) * (0.03F + 0.1F * walk) + 0.04F;
            rightBack[i].xRot += Mth.sin(ageInTicks * 0.05F - lag + 2.0F) * (0.03F + 0.1F * walk) + 0.04F;
            leftBack[i].zRot += Mth.sin(phase - lag) * 0.06F * walk;
            rightBack[i].zRot -= Mth.sin(phase - lag) * 0.06F * walk;
        }

        // ---------------- раскрытие лица (скример)
        if (reveal > 0.0F) {
            float jitter = reveal < 0.35F ? Mth.sin(ageInTicks * 9.0F) * 0.6F * (1.0F - reveal) : 0.0F;
            float off = Mth.clamp((reveal - 0.25F) / 0.35F, 0.0F, 1.0F);
            censor.x += jitter + off * 13.0F;
            censor.y += off * 7.0F;
            censor.zRot += off * 1.1F;
            censor.xRot -= off * 0.4F;
            float lunge = Mth.clamp((reveal - 0.45F) / 0.4F, 0.0F, 1.0F);
            jaw.xRot = 0.15F + lunge * 0.75F;
            head.xRot = Mth.lerp(reveal, head.xRot, 0.12F);
            head.zRot = Mth.lerp(reveal, head.zRot, 0.0F) + (lunge > 0.0F ? Mth.sin(ageInTicks * 6.0F) * 0.05F : 0.0F);
            neck.xRot = Mth.lerp(reveal, neck.xRot, 0.25F + lunge * 0.3F);
            rightArm.xRot = Mth.lerp(lunge, rightArm.xRot, -1.35F);
            leftArm.xRot = Mth.lerp(lunge, leftArm.xRot, -1.25F);
            rightArm.zRot = Mth.lerp(lunge, rightArm.zRot, -0.25F);
            leftArm.zRot = Mth.lerp(lunge, leftArm.zRot, 0.25F);
            rightFingers.xRot = Mth.lerp(lunge, rightFingers.xRot, -0.4F);
            leftFingers.xRot = Mth.lerp(lunge, leftFingers.xRot, -0.4F);
        }
    }
}
