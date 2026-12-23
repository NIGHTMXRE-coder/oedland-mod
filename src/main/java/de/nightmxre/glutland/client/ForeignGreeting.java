package de.nightmxre.glutland.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

/** Fallout Additions greets every player with the welcome text of another modpack. This hides it. */
@Mod.EventBusSubscriber(modid = "glutland", value = Dist.CLIENT)
public final class ForeignGreeting {
    private static final String GREEN = "\u00a7a";
    private static final String[] LINES = {"Welcome to After The Nukes!", "The modpack has now reached",
            "We hope you enjoy the experience.", "Enjoy the Fallout!"};

    private ForeignGreeting() {
    }

    @SubscribeEvent
    public static void onMessage(ClientChatReceivedEvent.System event) {
        if (!ModList.get().isLoaded("fallout_additions")) return;
        String text = event.getMessage().getString();
        if (!text.startsWith(GREEN)) return;
        String line = text.substring(GREEN.length());
        boolean greeting = line.isEmpty();
        for (String start : LINES) greeting |= line.startsWith(start);
        if (greeting) event.setCanceled(true);
    }
}
