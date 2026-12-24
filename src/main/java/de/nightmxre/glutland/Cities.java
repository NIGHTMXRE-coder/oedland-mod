package de.nightmxre.glutland;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.ModList;
import org.apache.logging.log4j.LogManager;

import java.util.function.Function;

/** Where raiders are at home: the streets of The Lost Cities, if that mod is there, and raider camps. */
public final class Cities {
    private static final String LOST_CITIES = "lostcities";
    private static final String API = "mcjty.lostcities.api.";
    private static final TagKey<Structure> CAMPS =
            TagKey.create(Registries.STRUCTURE, new ResourceLocation("glutland", "raider_camps"));

    /** The Lost Cities' own interface, handed over while the game starts. Not needed to build this mod. */
    private static Object lostCities;

    private Cities() {
    }

    static void askForLostCities() {
        if (!ModList.get().isLoaded(LOST_CITIES)) return;
        InterModComms.sendTo(LOST_CITIES, "getLostCities", () -> (Function<Object, Void>) api -> {
            lostCities = api;
            return null;
        });
    }

    public static boolean at(ServerLevel level, BlockPos pos) {
        if (level.structureManager().getStructureWithPieceAt(pos, CAMPS).isValid()) return true;
        if (lostCities == null) return false;
        try {
            Object info = Class.forName(API + "ILostCities").getMethod("getLostInfo", Level.class)
                    .invoke(lostCities, level);
            if (info == null) return false;
            Object chunk = Class.forName(API + "ILostCityInformation").getMethod("getChunkInfo", int.class, int.class)
                    .invoke(info, pos.getX() >> 4, pos.getZ() >> 4);
            return (Boolean) Class.forName(API + "ILostChunkInfo").getMethod("isCity").invoke(chunk);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LogManager.getLogger().warn("Glutland cannot ask The Lost Cities where the cities are", e);
            lostCities = null;
            return false;
        }
    }
}
