package de.nightmxre.glutland.client;

import de.nightmxre.glutland.entity.RustTick;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class TickModel extends HierarchicalModel<RustTick> {
    private final ModelPart root;
    private final ModelPart[] legs = new ModelPart[6];

    public TickModel(ModelPart root) {
        this.root = root;
        for (int i = 0; i < 6; i++) legs[i] = root.getChild("leg" + i);
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5f, -5f, -4f, 10, 6, 10)
                        .texOffs(0, 16).addBox(-3f, -7f, -2f, 6, 2, 7)
                        .texOffs(0, 26).addBox(-3f, -3f, -8f, 6, 4, 4)
                        .texOffs(40, 0).addBox(-3f, 0f, -10f, 1, 1, 3)
                        .texOffs(40, 0).addBox(2f, 0f, -10f, 1, 1, 3),
                PartPose.offset(0f, 20f, 0f));
        for (int i = 0; i < 6; i++) {
            boolean right = i < 3;
            float z = -3f + (i % 3) * 3.5f;
            root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(30, 26)
                            .addBox(right ? -8f : 0f, -1f, -1f, 8, 2, 2),
                    PartPose.offsetAndRotation(right ? -4f : 4f, 20f, z, 0f, 0f, right ? -0.5f : 0.5f));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(RustTick entity, float swing, float amount, float age, float yaw, float pitch) {
        for (int i = 0; i < 6; i++) {
            float side = i < 3 ? -1f : 1f;
            float phase = (i % 2) * (float) Math.PI;
            legs[i].yRot = Mth.cos(swing * 1.3f + phase) * 0.6f * amount;
            legs[i].zRot = side * (0.5f - Math.abs(Mth.sin(swing * 1.3f + phase)) * 0.4f * amount);
        }
    }
}
