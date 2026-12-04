package com.divinedread.client.render;

import com.divinedread.DivineDread;
import com.divinedread.entity.WatcherEntity;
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

/** Наблюдатель: 3.5 блока, длинная шея, гладкая голова без лица, руки до колен. */
@OnlyIn(Dist.CLIENT)
public class WatcherModel extends HierarchicalModel<WatcherEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(DivineDread.id("watcher"), "main");
    private final ModelPart root;
    private final ModelPart neck;
    private final ModelPart head;

    public WatcherModel(ModelPart root) {
        this.root = root;
        ModelPart body = root.getChild("body");
        this.neck = body.getChild("neck");
        this.head = neck.getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, 0.0F, -1.5F, 3, 24, 3), PartPose.offset(-1.8F, 0.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, 0.0F, -1.5F, 3, 24, 3), PartPose.offset(1.8F, 0.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-3.0F, -18.0F, -1.5F, 6, 18, 3), PartPose.ZERO);
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(30, 0).addBox(-1.0F, -8.0F, -1.0F, 2, 8, 2), PartPose.offset(0.0F, -18.0F, 0.0F));
        neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(38, 0).addBox(-2.5F, -7.0F, -2.5F, 5, 7, 5), PartPose.offset(0.0F, -8.0F, 0.0F));
        body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(30, 12).addBox(-1.0F, 0.0F, -1.0F, 2, 28, 2), PartPose.offset(-4.0F, -17.0F, 0.0F));
        body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(30, 12).addBox(-1.0F, 0.0F, -1.0F, 2, 28, 2), PartPose.offset(4.0F, -17.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(WatcherEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        neck.xRot = 0.15F;
        head.zRot = 0.3F + Mth.sin(ageInTicks * 0.02F) * 0.15F;
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
    }
}
