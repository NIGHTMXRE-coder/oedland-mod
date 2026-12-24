package de.nightmxre.glutland.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Settings that start differently with Glutland: Minecraft's own music is off, and R no longer reloads
 * the shaders, because it reloads the gun. Applied once, so the player can change both back.
 */
@Mod.EventBusSubscriber(modid = "glutland", value = Dist.CLIENT)
public final class FirstStartSettings {
    private static boolean done;

    private FirstStartSettings() {
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (done || event.phase != TickEvent.Phase.END || minecraft.getOverlay() != null) return;
        done = true;
        Path marker = FMLPaths.CONFIGDIR.get().resolve("glutland-first-start-done.txt");
        if (Files.exists(marker)) return;

        minecraft.options.getSoundSourceOptionInstance(SoundSource.MUSIC).set(0.0);
        for (KeyMapping key : minecraft.options.keyMappings) {
            // The name Oculus gives its "reload shaders" key.
            if (key.getName().equals("iris.keybind.reload") && key.getKey().getValue() == GLFW.GLFW_KEY_R) {
                minecraft.options.setKey(key, InputConstants.UNKNOWN);
            }
        }
        KeyMapping.resetMapping();
        minecraft.options.save();
        try {
            Files.writeString(marker, "Music off and reload-shaders key freed. Delete this file to apply again.\n");
        } catch (IOException e) {
            LogUtils.getLogger().warn("Could not remember that the first start settings were applied", e);
        }
    }
}
