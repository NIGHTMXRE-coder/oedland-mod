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
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Puts life on the surface around players. Most creatures of the installed mods only appear in the dark,
 * and the armored faction soldiers never despawn when spawned by the game, so both are handled here.
 */
@Mod.EventBusSubscriber(modid = "glutland")
public final class WastelandSpawner {
    private static final String PATROL_TAG = "glutland_patrol";
    private static final int ROAMER_CAP = 9;

    private record Group(String id, int weight, int min, int max) {}

    private static final Group[] ROAMERS = {
            new Group("marsfalloutmobs:feral_ghoul", 22, 1, 3),
            new Group("marsfalloutmobs:radroach", 14, 2, 3),
            new Group("marsfalloutmobs:mole_rat", 10, 1, 2),
            new Group("marsfalloutmobs:gecko", 10, 2, 3),
            new Group("marsfalloutmobs:radscorpion", 6, 1, 1),
            new Group("marsfalloutmobs:raider", 12, 1, 3),
            new Group("marsfalloutmobs:yao_guai", 2, 1, 1),
            new Group("fallout_wastelands_:raiderscavanger", 12, 1, 3),
            new Group("fallout_wastelands_:raider_dustwalker", 6, 1, 2),
            new Group("fallout_wastelands_:cannibal_00", 4, 1, 2),
            new Group("fallout_wastelands_:lobotomite_walker", 3, 1, 2),
    };
    private static final Set<String> ROAMER_IDS = Stream.of(ROAMERS).map(Group::id).collect(Collectors.toSet());

    private static final String ARMOR = "fallout_inspired_power_armor:";
    private static final String[] BROTHERHOOD = {"brotherhood_t_45soldier", "brotherhood_t_51", "brotherhood_t_60"};
    private static final String[] ENCLAVE = {"enclavex_01soldier", "enclave_x_02soldier"};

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
            if (random.nextFloat() < 0.4f) roam(level, player, random);
            // One chance in 144 every five seconds: a patrol about every twelve minutes.
            if (random.nextInt(144) == 0) patrol(level, player, random);
        }
    }

    private static void roam(ServerLevel level, ServerPlayer player, RandomSource random) {
        int nearby = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(80, 128, 80),
                mob -> ROAMER_IDS.contains(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(mob.getType())))).size();
        if (nearby >= ROAMER_CAP) return;

        int total = 0;
        for (Group group : ROAMERS) total += group.weight();
        int roll = random.nextInt(total);
        for (Group group : ROAMERS) {
            roll -= group.weight();
            if (roll >= 0) continue;
            BlockPos center = around(level, player, random, 32, 56);
            if (center == null) return;
            int count = group.min() + random.nextInt(group.max() - group.min() + 1);
            for (int i = 0; i < count; i++) spawn(level, group.id(), center, random);
            return;
        }
    }

    private static void patrol(ServerLevel level, ServerPlayer player, RandomSource random) {
        boolean present = !level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(128),
                mob -> mob.getPersistentData().getBoolean(PATROL_TAG)).isEmpty();
        if (present) return;
        BlockPos center = around(level, player, random, 48, 72);
        if (center == null) return;

        List<String> members = new ArrayList<>();
        float kind = random.nextFloat();
        if (kind < 0.5f) {
            String soldier = ARMOR + BROTHERHOOD[random.nextInt(BROTHERHOOD.length)];
            members.add(soldier);
            members.add(soldier);
        } else if (kind < 0.7f) {
            String soldier = ARMOR + ENCLAVE[random.nextInt(ENCLAVE.length)];
            members.add(soldier);
            members.add(soldier);
        } else {
            members.add(ARMOR + "mutant");
            members.add(ARMOR + "mutant");
            members.add(ARMOR + "centuar");
        }
        for (String member : members) {
            Entity entity = spawn(level, member, center, random);
            if (entity != null) entity.getPersistentData().putBoolean(PATROL_TAG, true);
        }
    }

    /** The patrols are persistent by their own mod's choice, so they are taken away once nobody is near. */
    private static void removeDistantPatrols(ServerLevel level) {
        List<Entity> gone = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity.getPersistentData().getBoolean(PATROL_TAG) && level.getNearestPlayer(entity, 128) == null) {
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
