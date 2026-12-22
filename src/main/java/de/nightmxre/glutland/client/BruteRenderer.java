package de.nightmxre.glutland.client;

import de.nightmxre.glutland.Glutland;
import de.nightmxre.glutland.entity.SlagBrute;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class BruteRenderer extends MobRenderer<SlagBrute, BruteModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(Glutland.ID, "brute"), "main");
    private static final ResourceLocation TEXTURE = new ResourceLocation(Glutland.ID, "textures/entity/schlacker.png");
    private static final RenderType GLOW = RenderType.eyes(new ResourceLocation(Glutland.ID, "textures/entity/schlacker_eyes.png"));

    public BruteRenderer(EntityRendererProvider.Context context) {
        super(context, new BruteModel(context.bakeLayer(LAYER)), 1.0f);
        addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return GLOW;
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(SlagBrute entity) {
        return TEXTURE;
    }
}
