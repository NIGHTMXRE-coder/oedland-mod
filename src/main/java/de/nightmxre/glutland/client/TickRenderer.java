package de.nightmxre.glutland.client;

import de.nightmxre.glutland.Glutland;
import de.nightmxre.glutland.entity.RustTick;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class TickRenderer extends MobRenderer<RustTick, TickModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(Glutland.ID, "tick"), "main");
    private static final ResourceLocation TEXTURE = new ResourceLocation(Glutland.ID, "textures/entity/rostzecke.png");

    public TickRenderer(EntityRendererProvider.Context context) {
        super(context, new TickModel(context.bakeLayer(LAYER)), 0.4f);
    }

    @Override
    public ResourceLocation getTextureLocation(RustTick entity) {
        return TEXTURE;
    }
}
