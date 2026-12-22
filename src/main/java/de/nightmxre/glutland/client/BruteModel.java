package de.nightmxre.glutland.client;

import de.nightmxre.glutland.entity.SlagBrute;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class BruteModel extends HierarchicalModel<SlagBrute> {
    private final ModelPart root;
    private final ModelPart body, head, rightArm, leftArm, rightLeg, leftLeg;

    public BruteModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        head = body.getChild("head");
        rightArm = body.getChild("right_arm");
        leftArm = body.getChild("left_arm");
        rightLeg = root.getChild("right_leg");
        leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-11f, -18f, -7f, 22, 16, 14)
                        .texOffs(0, 30).addBox(-7f, -2f, -5f, 14, 8, 10)
                        .texOffs(72, 0).addBox(-9f, -24f, 1f, 4, 7, 4)
                        .texOffs(72, 0).addBox(3f, -26f, 2f, 5, 9, 4)
                        .texOffs(72, 0).addBox(-2f, -22f, 3f, 3, 5, 3),
                PartPose.offsetAndRotation(0f, 3f, 0f, 0.25f, 0f, 0f));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(48, 30).addBox(-5f, -6f, -9f, 10, 9, 9)
                        .texOffs(88, 30).addBox(-6f, 1f, -10f, 12, 4, 8),
                PartPose.offset(0f, -10f, -6f));
        body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(0, 50).addBox(-8f, -3f, -4f, 8, 16, 8)
                        .texOffs(32, 50).addBox(-10f, 11f, -5f, 11, 11, 10),
                PartPose.offset(-11f, -13f, 0f));
        body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                        .texOffs(0, 50).mirror().addBox(0f, -3f, -4f, 8, 16, 8)
                        .texOffs(32, 50).addBox(-1f, 11f, -5f, 11, 11, 10),
                PartPose.offset(11f, -13f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(80, 50).addBox(-4f, 0f, -4f, 8, 15, 8),
                PartPose.offset(-5f, 9f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(80, 50).mirror().addBox(-4f, 0f, -4f, 8, 15, 8),
                PartPose.offset(5f, 9f, 0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(SlagBrute entity, float swing, float amount, float age, float yaw, float pitch) {
        head.yRot = yaw * Mth.DEG_TO_RAD * 0.7f;
        head.xRot = pitch * Mth.DEG_TO_RAD * 0.5f - 0.2f;
        rightLeg.xRot = Mth.cos(swing * 0.6f) * 0.9f * amount;
        leftLeg.xRot = Mth.cos(swing * 0.6f + Mth.PI) * 0.9f * amount;
        rightArm.xRot = Mth.cos(swing * 0.6f + Mth.PI) * 0.7f * amount - 0.2f;
        leftArm.xRot = Mth.cos(swing * 0.6f) * 0.7f * amount - 0.2f;
        body.xRot = entity.isCharging() ? 0.65f : 0.25f + Mth.sin(age * 0.06f) * 0.03f;
        if (attackTime > 0f) {
            float strike = Mth.sin(attackTime * Mth.PI);
            rightArm.xRot -= strike * 2.0f;
            leftArm.xRot -= strike * 2.0f;
        }
    }
}
