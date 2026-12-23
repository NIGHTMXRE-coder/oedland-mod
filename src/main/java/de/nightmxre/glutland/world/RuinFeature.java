package de.nightmxre.glutland.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Leftovers of the old world: a collapsed house with its furniture, a rusted car or a leaning power pole.
 * Blocks and loot come from the installed wasteland mod.
 */
public class RuinFeature extends Feature<NoneFeatureConfiguration> {
    /** Container block, loot table. */
    private static final String[][] CONTAINERS = {
            {"fridge", "foodtier_1"}, {"medical_box", "hospitaltier_1"}, {"ammo_box", "ammotier_1"},
            {"locker", "civiliantier_1"}, {"filing_cabinet", "scavangertier_1"}, {"trash_bin", "trashtier_1"}};
    private static final String[] CLUTTER = {"tire_stack", "metal_barrel", "radiation_barrel", "television", "oven", "sandbags"};
    private static final String ADDITIONS = "fallout_additions:";
    private static final String[] SOFAS = {"orange_sofa", "green_sofa", "white_sofa", "blue_sofa"};

    public RuinFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos base = Ground.surface(level, context.origin().getX(), context.origin().getZ());
        if (!Ground.isSoil(level.getBlockState(base.below()))) return false;

        float kind = random.nextFloat();
        if (kind < 0.55f) return house(level, random, base);
        if (kind < 0.80f) return car(level, random, base);
        return pole(level, random, base);
    }

    private static boolean flat(WorldGenLevel level, BlockPos base, int width, int depth) {
        for (int x = 0; x < width; x += Math.max(1, width - 1)) {
            for (int z = 0; z < depth; z += Math.max(1, depth - 1)) {
                int y = Ground.surface(level, base.getX() + x, base.getZ() + z).getY();
                if (Math.abs(y - base.getY()) > 2) return false;
            }
        }
        return true;
    }

    private static BlockState facing(BlockState state, Direction direction) {
        return state.trySetValue(BlockStateProperties.HORIZONTAL_FACING, direction);
    }

    private static boolean house(WorldGenLevel level, RandomSource random, BlockPos base) {
        int width = 6 + random.nextInt(4);
        int depth = 6 + random.nextInt(4);
        if (!flat(level, base, width, depth)) return false;

        boolean brick = random.nextBoolean();
        BlockState wall = brick ? Ground.modBlock("wasteland_cracked_brick", Blocks.BRICKS)
                : Ground.modBlock("cracked_wasteland_concrete", Blocks.CRACKED_STONE_BRICKS);
        BlockState planks = Ground.modBlock("molder_wood_planks", Blocks.SPRUCE_PLANKS);
        BlockState foundation = Ground.modBlock("wasteland_stone", Blocks.COBBLESTONE);

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < depth; z++) {
                BlockState floor = random.nextFloat() < 0.75f ? planks
                        : Ground.modBlock("wastelandgravel", Blocks.GRAVEL);
                level.setBlock(base.offset(x, -1, z), floor, 2);
                for (int y = -2; y >= -3; y--) {
                    BlockPos below = base.offset(x, y, z);
                    if (level.getBlockState(below).isAir()) level.setBlock(below, foundation, 2);
                }
                for (int y = 0; y < 5; y++) level.setBlock(base.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);

                boolean edge = x == 0 || z == 0 || x == width - 1 || z == depth - 1;
                boolean corner = (x == 0 || x == width - 1) && (z == 0 || z == depth - 1);
                if (!edge) continue;
                boolean door = z == 0 && x == width / 2;
                int height = door ? 0 : corner ? 3 + random.nextInt(2) : random.nextInt(4);
                for (int y = 0; y < height; y++) {
                    if (y == 1 && !corner && random.nextFloat() < 0.45f) continue;
                    level.setBlock(base.offset(x, y, z), wall, 2);
                }
            }
        }

        // A few of the houses used to be gambling dens.
        BlockState slots = Ground.optionalBlock(ADDITIONS + "slot_machine");
        if (slots != null && random.nextFloat() < 0.08f) {
            casino(level, random, base, width, depth, slots);
            return true;
        }

        // Furniture along the back wall, clutter in the room.
        for (int x = 1; x < width - 1; x++) {
            float roll = random.nextFloat();
            BlockPos at = base.offset(x, 0, depth - 2);
            if (roll < 0.28f) {
                String[] container = CONTAINERS[random.nextInt(CONTAINERS.length)];
                String table = random.nextFloat() < 0.04f ? "militarytier_1" : container[1];
                container(level, random, at, facing(Ground.modBlock(container[0], Blocks.CHEST), Direction.NORTH), table);
            }
        }
        for (int x = 1; x < width - 1; x++) {
            for (int z = 1; z < depth - 3; z++) {
                if (random.nextFloat() >= 0.08f) continue;
                String name = CLUTTER[random.nextInt(CLUTTER.length)];
                Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                level.setBlock(base.offset(x, 0, z), facing(Ground.modBlock(name, Blocks.COBBLESTONE_SLAB), direction), 2);
            }
        }
        livingRoom(level, random, base, width, depth);
        return true;
    }

    /** Sofa, table and traces of the people who came later. */
    private static void livingRoom(WorldGenLevel level, RandomSource random, BlockPos base, int width, int depth) {
        if (random.nextFloat() < 0.5f) {
            boolean left = random.nextBoolean();
            BlockState sofa = Ground.optionalBlock(ADDITIONS + SOFAS[random.nextInt(SOFAS.length)]);
            if (sofa != null) {
                BlockPos at = base.offset(left ? 1 : width - 2, 0, 1 + random.nextInt(depth - 3));
                level.setBlock(at, facing(sofa, left ? Direction.EAST : Direction.WEST), 2);
            }
        }
        if (random.nextFloat() < 0.35f) {
            BlockState table = Ground.optionalBlock(ADDITIONS + "table");
            if (table != null) level.setBlock(base.offset(width / 2, 0, depth / 2), table, 2);
        }
        if (random.nextFloat() < 0.10f) {
            BlockState splash = Ground.optionalBlock(ADDITIONS + "blood_splash");
            BlockPos at = base.offset(1 + random.nextInt(width - 2), 0, 1 + random.nextInt(depth - 3));
            if (splash != null && level.getBlockState(at).isAir()) level.setBlock(at, splash, 2);
        }
        if (random.nextFloat() < 0.05f) {
            BlockState meat = Ground.optionalBlock(ADDITIONS + "meatbag");
            BlockPos at = base.offset(1 + random.nextInt(width - 2), 0, 1 + random.nextInt(depth - 3));
            if (meat != null && level.getBlockState(at).isAir()) level.setBlock(at, meat, 2);
        }
    }

    private static void casino(WorldGenLevel level, RandomSource random, BlockPos base, int width, int depth,
                               BlockState slots) {
        for (int x = 1; x < width - 1; x += 2) {
            level.setBlock(base.offset(x, 0, depth - 2), facing(slots, Direction.NORTH), 2);
        }
        BlockState table = Ground.optionalBlock(ADDITIONS + "casino_table");
        if (table != null) {
            level.setBlock(base.offset(width / 2 - 1, 0, depth / 2 - 1), table, 2);
            level.setBlock(base.offset(width / 2, 0, depth / 2 - 1), table, 2);
        }
        container(level, random, base.offset(1, 0, 1),
                facing(Ground.modBlock("locker", Blocks.CHEST), Direction.EAST), "civiliantier_1");
    }

    private static void container(WorldGenLevel level, RandomSource random, BlockPos pos, BlockState block, String table) {
        level.setBlock(pos, block, 2);
        RandomizableContainerBlockEntity.setLootTable(level, random, pos,
                new ResourceLocation(Ground.WASTELANDS, "chests/" + table));
    }

    private static boolean car(WorldGenLevel level, RandomSource random, BlockPos base) {
        if (!flat(level, base, 5, 5)) return false;
        Direction forward = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction side = forward.getClockWise();
        BlockState paint = random.nextBoolean() ? Ground.modBlock("rust_block", Blocks.WEATHERED_COPPER)
                : Ground.modBlock("rusty_sheetmetalblock", Blocks.BROWN_TERRACOTTA);
        for (int length = 0; length < 5; length++) {
            for (int across = 0; across < 2; across++) {
                BlockPos at = base.relative(forward, length).relative(side, across);
                boolean wheel = length == 0 || length == 4;
                level.setBlock(at, wheel ? Blocks.BLACK_CONCRETE.defaultBlockState() : paint, 2);
                if (length >= 1 && length <= 3 && random.nextFloat() < 0.85f) {
                    level.setBlock(at.above(), length == 2 ? paint : Blocks.IRON_BARS.defaultBlockState(), 2);
                }
            }
        }
        return true;
    }

    private static boolean pole(WorldGenLevel level, RandomSource random, BlockPos base) {
        int height = 7 + random.nextInt(3);
        BlockState wood = Ground.modBlock("molder_wood_log", Blocks.SPRUCE_LOG);
        for (int y = 0; y < height; y++) level.setBlock(base.above(y), wood, 2);
        Direction arm = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        for (int step = -2; step <= 2; step++) {
            BlockPos at = base.above(height - 1).relative(arm, step);
            level.setBlock(at, wood.trySetValue(RotatedPillarBlock.AXIS, arm.getAxis()), 2);
            if (Math.abs(step) == 2) level.setBlock(at.below(), Blocks.CHAIN.defaultBlockState(), 2);
        }
        return true;
    }
}
