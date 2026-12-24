package de.nightmxre.glutland;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Puts life on the surface around players. Most creatures of the installed mods only appear in the dark,
 * and the super mutants never despawn when spawned by the game, so both are handled here.
 */
@Mod.EventBusSubscriber(modid = "glutland")
public final class WastelandSpawner {
    private static final String PATROL_TAG = "glutland_patrol";
    /** For lone creatures that, like the patrols, would never despawn on their own. */
    private static final String STRAY_TAG = "glutland_stray";
    private static final String ADDITIONS = "fallout_additions:";
    private static final int ROAMER_CAP = 3;
    private static final int CITY_ROAMER_CAP = 8;

    private record Group(String id, int weight, int min, int max) {}

    /** Out in the open it is mostly animals and the odd ghoul. */
    private static final Group[] ROAMERS = {
            new Group("marsfalloutmobs:feral_ghoul", 22, 1, 2),
            new Group("marsfalloutmobs:radroach", 14, 1, 3),
            new Group("marsfalloutmobs:mole_rat", 10, 1, 2),
            new Group("marsfalloutmobs:gecko", 10, 1, 2),
            new Group("marsfalloutmobs:radscorpion", 6, 1, 1),
            new Group("marsfalloutmobs:raider", 3, 1, 2),
            new Group("marsfalloutmobs:yao_guai", 2, 1, 1),
            new Group("fallout_wastelands_:raiderscavanger", 2, 1, 2),
            // Only there with Fallout Additions; the two robots leave players alone.
            new Group("fallout_additions:nightstalker", 4, 1, 1),
            new Group("fallout_additions:mr_handy", 2, 1, 1),
            new Group("fallout_additions:securitron_police", 1, 1, 1),
    };
    private static final Group[] CITY_ROAMERS = {
            new Group("marsfalloutmobs:raider", 12, 2, 3),
            new Group("fallout_wastelands_:raiderscavanger", 12, 1, 3),
            new Group("fallout_wastelands_:raider_dustwalker", 6, 1, 2),
            new Group("fallout_wastelands_:cannibal_00", 3, 1, 2),
            new Group("marsfalloutmobs:feral_ghoul", 8, 1, 3),
    };

    private static final String SQUAD = "fallout_inspired_power_armor:";

    private WastelandSpawner() {
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD || level.getGameTime() % 100 != 0) return;
        removeDistantPatrols(level);
        if (level.getDifficulty() == Difficulty.PEACEFUL
                || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) return;

        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) continue;
            RandomSource random = level.getRandom();
            boolean city = Cities.at(level, player.blockPosition());
            if (random.nextFloat() < (city ? 0.25f : 0.07f)) roam(level, player, random, city);
            // One chance in 960 every five seconds: super mutants about every eighty minutes.
            if (random.nextInt(960) == 0) patrol(level, player, random);
        }
    }

    private static void roam(ServerLevel level, ServerPlayer player, RandomSource random, boolean city) {
        if (SpawnControl.around(level, player.blockPosition(), false) >= (city ? CITY_ROAMER_CAP : ROAMER_CAP)) {
            return;
        }

        List<Group> available = Stream.of(city ? CITY_ROAMERS : ROAMERS)
                .filter(group -> ForgeRegistries.ENTITY_TYPES.containsKey(new ResourceLocation(group.id())))
                .toList();
        int total = 0;
        for (Group group : available) total += group.weight();
        if (total == 0) return;
        int roll = random.nextInt(total);
        for (Group group : available) {
            roll -= group.weight();
            if (roll >= 0) continue;
            BlockPos center = around(level, player, random, 32, 56);
            if (center == null) return;
            int count = group.min() + random.nextInt(group.max() - group.min() + 1);
            for (int i = 0; i < count; i++) {
                Entity entity = spawn(level, group.id(), center, random);
                if (entity != null && group.id().startsWith(ADDITIONS)) {
                    entity.getPersistentData().putBoolean(STRAY_TAG, true);
                }
            }
            return;
        }
    }

    private static void patrol(ServerLevel level, ServerPlayer player, RandomSource random) {
        boolean present = !level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(128),
                mob -> mob.getPersistentData().getBoolean(PATROL_TAG)).isEmpty();
        if (present) return;
        BlockPos center = around(level, player, random, 48, 72);
        if (center == null) return;

        // Fallout Additions has the better looking super mutants.
        boolean additions = ForgeRegistries.ENTITY_TYPES.containsKey(new ResourceLocation(ADDITIONS + "super_mutant"));
        String[] members = additions
                ? new String[] {ADDITIONS + "super_mutant", ADDITIONS + "super_mutant_heavy", SQUAD + "centuar"}
                : new String[] {SQUAD + "mutant", SQUAD + "mutant", SQUAD + "centuar"};
        for (String member : members) {
            Entity entity = spawn(level, member, center, random);
            if (entity != null) entity.getPersistentData().putBoolean(PATROL_TAG, true);
        }
    }

    /** These creatures are persistent by their own mod's choice, so they are taken away once nobody is near. */
    private static void removeDistantPatrols(ServerLevel level) {
        List<Entity> gone = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            boolean ours = entity.getPersistentData().getBoolean(PATROL_TAG)
                    || entity.getPersistentData().getBoolean(STRAY_TAG);
            // Somebody who gave one a name tag wants to keep it.
            if (ours && !entity.hasCustomName() && level.getNearestPlayer(entity, 128) == null) {
                gone.add(entity);
            }
        }
        gone.forEach(Entity::discard);
    }

    /** A spot on the surface at the given distance from the player, or null if it does not fit. */
    private static BlockPos around(ServerLevel level, ServerPlayer player, RandomSource random, int near, int far) {
        double angle = random.nextDouble() * Math.PI * 2;
        int distance = near + random.nextInt(far - near + 1);
        int x = player.getBlockX() + (int) Math.round(Math.cos(angle) * distance);
        int z = player.getBlockZ() + (int) Math.round(Math.sin(angle) * distance);
        return standable(level, x, z);
    }

    private static BlockPos standable(ServerLevel level, int x, int z) {
        if (!level.isPositionEntityTicking(new BlockPos(x, level.getSeaLevel(), z))) return null;
        BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        if (!level.getFluidState(pos).isEmpty()) return null;
        if (!level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) return null;
        return pos;
    }

    private static Entity spawn(ServerLevel level, String id, BlockPos center, RandomSource random) {
        ResourceLocation key = new ResourceLocation(id);
        if (!ForgeRegistries.ENTITY_TYPES.containsKey(key)) return null;
        BlockPos pos = standable(level, center.getX() + random.nextInt(5) - 2, center.getZ() + random.nextInt(5) - 2);
        if (pos == null) return null;
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(key);
        return type.spawn(level, pos, MobSpawnType.EVENT);
    }
}
