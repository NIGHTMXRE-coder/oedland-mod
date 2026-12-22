package de.nightmxre.glutland.client;

import de.nightmxre.glutland.entity.Husk;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gaunt figure with thin limbs and a bony ridge down the back. */
public class HuskModel extends HumanoidModel<Husk> {
    public HuskModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0f);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5f, -7.5f, -4f, 7, 8, 7),
                PartPose.offset(0f, 0f, -1f));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(16, 16).addBox(-4f, 0f, -2f, 8, 12, 4)
                        .texOffs(44, 34).addBox(-1f, 1f, 2f, 2, 2, 2)
                        .texOffs(44, 34).addBox(-1f, 4f, 2f, 2, 2, 1)
                        .texOffs(44, 34).addBox(-1f, 7f, 2f, 2, 2, 1),
                PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-2f, -2f, -1.5f, 3, 14, 3),
                PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1f, -2f, -1.5f, 3, 14, 3),
                PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.5f, 0f, -1.5f, 3, 12, 3),
                PartPose.offset(-2f, 12f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.5f, 0f, -1.5f, 3, 12, 3),
                PartPose.offset(2f, 12f, 0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(Husk entity, float swing, float amount, float age, float yaw, float pitch) {
        super.setupAnim(entity, swing, amount, age, yaw, pitch);
        AnimationUtils.animateZombieArms(leftArm, rightArm, entity.isAggressive(), attackTime, age);
        head.zRot = (float) Math.sin(age * 0.07f) * 0.12f;
    }
}
