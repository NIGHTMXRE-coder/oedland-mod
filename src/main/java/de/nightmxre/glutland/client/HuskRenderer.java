package de.nightmxre.glutland.client;

import de.nightmxre.glutland.Glutland;
import de.nightmxre.glutland.entity.Husk;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class HuskRenderer extends HumanoidMobRenderer<Husk, HuskModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(Glutland.ID, "husk"), "main");
    private final ResourceLocation texture;

    public HuskRenderer(EntityRendererProvider.Context context, String name) {
        super(context, new HuskModel(context.bakeLayer(LAYER)), 0.5f);
        texture = new ResourceLocation(Glutland.ID, "textures/entity/" + name + ".png");
        RenderType glow = RenderType.eyes(new ResourceLocation(Glutland.ID, "textures/entity/" + name + "_eyes.png"));
        addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return glow;
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(Husk entity) {
        return texture;
    }
}
