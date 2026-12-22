package de.nightmxre.glutland.client;

import de.nightmxre.glutland.Glutland;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;

/** The heavy frame: one mesh per armour slot, texture 128x64. */
public final class FrameArmorModel {
    public static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static ModelLayerLocation layer(EquipmentSlot slot) {
        return new ModelLayerLocation(new ResourceLocation(Glutland.ID, "frame"), slot.getName());
    }

    public static LayerDefinition create(EquipmentSlot slot) {
        CubeListBuilder head = CubeListBuilder.create();
        CubeListBuilder body = CubeListBuilder.create();
        CubeListBuilder rightArm = CubeListBuilder.create();
        CubeListBuilder leftArm = CubeListBuilder.create();
        CubeListBuilder rightLeg = CubeListBuilder.create();
        CubeListBuilder leftLeg = CubeListBuilder.create();
        CubeDeformation shell = new CubeDeformation(0.8f);
        switch (slot) {
            case HEAD -> head.texOffs(0, 0).addBox(-4f, -8f, -4f, 8, 8, 8, shell)
                    .texOffs(96, 0).addBox(-3.5f, -5.5f, -5.6f, 7, 2, 1)
                    .texOffs(32, 0).addBox(-2.5f, -2.5f, -6f, 5, 3, 2)
                    .texOffs(32, 0).addBox(-1f, -10.5f, -3f, 2, 2, 7);
            case CHEST -> {
                body.texOffs(0, 16).addBox(-4f, 0f, -2f, 8, 12, 4, new CubeDeformation(1.0f))
                        .texOffs(48, 0).addBox(-4.5f, 1f, -4f, 9, 6, 2)
                        .texOffs(96, 4).addBox(-1.5f, 2.5f, -4.6f, 3, 3, 1)
                        .texOffs(72, 0).addBox(-4f, 0f, 3f, 8, 9, 3);
                rightArm.texOffs(24, 16).addBox(-3f, -2f, -2f, 4, 12, 4, shell)
                        .texOffs(48, 16).addBox(-5.5f, -4.5f, -3.5f, 7, 5, 7);
                leftArm.texOffs(24, 16).mirror().addBox(-1f, -2f, -2f, 4, 12, 4, shell)
                        .texOffs(48, 16).addBox(-1.5f, -4.5f, -3.5f, 7, 5, 7);
            }
            case LEGS -> {
                body.texOffs(0, 34).addBox(-4f, 9f, -2f, 8, 3, 4, new CubeDeformation(0.9f));
                rightLeg.texOffs(24, 34).addBox(-2f, 0f, -2f, 4, 9, 4, new CubeDeformation(0.7f))
                        .texOffs(40, 34).addBox(-2f, 3f, -3.8f, 4, 4, 1);
                leftLeg.texOffs(24, 34).mirror().addBox(-2f, 0f, -2f, 4, 9, 4, new CubeDeformation(0.7f))
                        .texOffs(40, 34).addBox(-2f, 3f, -3.8f, 4, 4, 1);
            }
            case FEET -> {
                rightLeg.texOffs(56, 34).addBox(-2.5f, 8f, -3.5f, 5, 4, 6, new CubeDeformation(0.6f));
                leftLeg.texOffs(56, 34).mirror().addBox(-2.5f, 8f, -3.5f, 5, 4, 6, new CubeDeformation(0.6f));
            }
            default -> { }
        }
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0f);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", head, PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", body, PartPose.ZERO);
        root.addOrReplaceChild("right_arm", rightArm, PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("left_arm", leftArm, PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("right_leg", rightLeg, PartPose.offset(-1.9f, 12f, 0f));
        root.addOrReplaceChild("left_leg", leftLeg, PartPose.offset(1.9f, 12f, 0f));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
