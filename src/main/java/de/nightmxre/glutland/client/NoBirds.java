package de.nightmxre.glutland.client;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** Nothing sings in the wasteland: the bird calls of Ambient Sounds stay silent. */
@Mod.EventBusSubscriber(modid = "glutland", value = Dist.CLIENT)
public final class NoBirds {
    private static final List<String> BIRDS = List.of("animals.bird", "animals.crow", "animals.mouring_dove",
            "animals.owl", "animals.seagull");

    private NoBirds() {
    }

    @SubscribeEvent
    public static void onSound(PlaySoundEvent event) {
        SoundInstance sound = event.getSound();
        if (sound == null) return;
        ResourceLocation id = sound.getLocation();
        if (id.getNamespace().equals("ambientsounds") && BIRDS.stream().anyMatch(id.getPath()::startsWith)) {
            event.setSound(null);
        }
    }
}
