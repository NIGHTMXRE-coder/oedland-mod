package de.nightmxre.glutland.client;

import de.nightmxre.glutland.LongDays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The game moves the sun along by itself between the server's updates, so it has to be slowed here too. */
@Mod.EventBusSubscriber(modid = "glutland", value = Dist.CLIENT)
public final class SmoothDays {
    private SmoothDays() {
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (event.phase != TickEvent.Phase.END || level == null || minecraft.isPaused()) return;
        if (level.dimension() != Level.OVERWORLD
                || !level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) return;
        long time = LongDays.slowed(level.getDayTime(), level.getGameTime());
        if (time != level.getDayTime()) level.setDayTime(time);
    }
}
