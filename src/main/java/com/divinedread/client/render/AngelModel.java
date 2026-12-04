package com.divinedread.client.render;

import com.divinedread.DivineDread;
import com.divinedread.entity.AngelEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Каменный ангел. Издалека плачет, закрыв лицо руками. Вблизи - тянет руки к тебе. */
@OnlyIn(Dist.CLIENT)
public class AngelModel extends HierarchicalModel<AngelEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(DivineDread.id("angel"), "main");
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;

    public AngelModel(ModelPart root) {
        this.root = root;
        ModelPart body = root.getChild("body");
        this.head = body.getChild("head");
        this.leftArm = body.getChild("left_arm");
        this.rightArm = body.getChild("right_arm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(26, 16).addBox(-5.0F, 0.0F, -3.5F, 10, 12, 7), PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-4.0F, -12.0F, -2.5F, 8, 12, 5), PartPose.offset(0.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8), PartPose.offset(0.0F, -12.0F, 0.0F));
        body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(60, 16).addBox(-1.5F, -1.0F, -1.5F, 3, 13, 3), PartPose.offset(-5.5F, -11.0F, 0.0F));
        body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(60, 16).addBox(-1.5F, -1.0F, -1.5F, 3, 13, 3), PartPose.offset(5.5F, -11.0F, 0.0F));
        body.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-0.5F, -6.0F, 0.0F, 1, 18, 12),
                PartPose.offsetAndRotation(-2.5F, -10.0F, 2.5F, 0.15F, -0.55F, 0.12F));
        body.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-0.5F, -6.0F, 0.0F, 1, 18, 12),
                PartPose.offsetAndRotation(2.5F, -10.0F, 2.5F, 0.15F, 0.55F, -0.12F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(AngelEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        var player = Minecraft.getInstance().player;
        boolean close = player != null && player.distanceToSqr(entity) < 9.0 * 9.0;
        if (close) {
            // тянется к тебе, рот приоткрыт
            rightArm.xRot = -1.45F;
            leftArm.xRot = -1.35F;
            rightArm.zRot = 0.12F;
            leftArm.zRot = -0.12F;
            head.xRot = -0.15F;
            head.zRot = 0.1F;
        } else {
            // плачет, закрыв лицо
            rightArm.xRot = -2.5F;
            leftArm.xRot = -2.5F;
            rightArm.zRot = -0.45F;
            leftArm.zRot = 0.45F;
            head.xRot = 0.4F;
        }
    }
}
