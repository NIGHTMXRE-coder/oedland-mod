package de.nightmxre.glutland;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Daylight lasts twice as long, twenty minutes instead of ten. Nights stay as they are. */
@Mod.EventBusSubscriber(modid = "glutland")
public final class LongDays {
    private LongDays() {
    }

    /**
     * To be called right after the game has moved the time on: every second tick of daylight is taken back.
     * Returns the time it should be.
     */
    public static long slowed(long dayTime, long gameTime) {
        long ofDay = Math.floorMod(dayTime, 24000L);
        return gameTime % 2 == 0 && ofDay > 0 && ofDay <= 12000 ? dayTime - 1 : dayTime;
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD
                || !level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) return;
        long time = slowed(level.getDayTime(), level.getGameTime());
        if (time != level.getDayTime()) level.setDayTime(time);
    }
}
