package de.nightmxre.glutland.client;

import de.nightmxre.glutland.Glutland;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "glutland", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class DustStormSetup {
    private DustStormSetup() {
    }

    @SubscribeEvent
    public static void particles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(Glutland.DUST_CLOUD.get(), sprites -> (type, level, x, y, z, speedX, speedY, speedZ) ->
                new DustPuff(level, x, y, z, speedX, speedY, speedZ, sprites, true));
        event.registerSpriteSet(Glutland.DUST_SPECK.get(), sprites -> (type, level, x, y, z, speedX, speedY, speedZ) ->
                new DustPuff(level, x, y, z, speedX, speedY, speedZ, sprites, false));
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent event) {
        // Below the hotbar and everything else on screen. Shader packs leave this layer alone.
        event.registerBelowAll("dust_haze", DustStorm::haze);
    }
}
