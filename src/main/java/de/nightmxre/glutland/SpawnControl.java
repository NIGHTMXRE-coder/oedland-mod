package de.nightmxre.glutland;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;

/**
 * The wasteland is a lonely place. The creature mods would fill it up, above all at night, so only a few
 * of their spawns are let through and never more than a handful at once. Raiders mostly keep to cities.
 */
@Mod.EventBusSubscriber(modid = "glutland")
public final class SpawnControl {
    private static final Set<String> MODS = Set.of("marsfalloutmobs", "fallout_wastelands_",
            "fallout_additions", "fallout_inspired_power_armor");
    private static final Set<String> RAIDERS = Set.of(
            "marsfalloutmobs:raider", "marsfalloutmobs:deadeye", "marsfalloutmobs:blight_knight",
            "marsfalloutmobs:b_ruin",
            "fallout_wastelands_:raiderscavanger", "fallout_wastelands_:raider_dustwalker",
            "fallout_wastelands_:blastmaster_raider", "fallout_wastelands_:cannibal_00",
            "fallout_wastelands_:cannibal_01", "fallout_wastelands_:cannibal_02",
            "fallout_wastelands_:lobotomite_walker");

    private static final int CITY_CAP = 8;
    private static final int WILD_CAP = 3;

    private SpawnControl() {
    }

    private static ResourceLocation id(Mob mob) {
        return ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
    }

    private static boolean isEnemy(Mob mob) {
        ResourceLocation id = id(mob);
        return id != null && MODS.contains(id.getNamespace()) && !(mob instanceof Animal);
    }

    private static boolean isRaider(Mob mob) {
        return RAIDERS.contains(String.valueOf(id(mob)));
    }

    /** How many enemies, or raiders only, are around this spot. */
    static int around(ServerLevel level, BlockPos pos, boolean raidersOnly) {
        AABB box = new AABB(pos).inflate(80, 32, 80);
        return level.getEntitiesOfClass(Mob.class, box,
                mob -> raidersOnly ? isRaider(mob) : isEnemy(mob)).size();
    }

    @SubscribeEvent
    public static void onNaturalSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL) return;
        ServerLevel level = event.getLevel().getLevel();
        Mob mob = event.getEntity();
        if (level.dimension() != Level.OVERWORLD || !isEnemy(mob)) return;

        BlockPos pos = BlockPos.containing(event.getX(), event.getY(), event.getZ());
        boolean raider = isRaider(mob);
        boolean city = raider && Cities.at(level, pos);
        float chance = city ? 0.5f : raider ? 0.03f : 0.15f;
        if (level.getRandom().nextFloat() >= chance
                || around(level, pos, city) >= (city ? CITY_CAP : WILD_CAP)) {
            event.setSpawnCancelled(true);
        }
    }

    /** Mars' raiders also send out their own patrols of up to six. Three is plenty. */
    @SubscribeEvent
    public static void onPatrol(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || !(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getEntity() instanceof Mob mob) || mob.getSpawnType() != MobSpawnType.PATROL) return;
        if (isRaider(mob) && around(level, mob.blockPosition(), true) >= 3) event.setCanceled(true);
    }
}
