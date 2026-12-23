package de.nightmxre.glutland.world;

import com.mojang.serialization.Codec;
import de.nightmxre.glutland.Glutland;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Leftovers of the old world: a collapsed house, a rusted car or a leaning power pole. */
public class RuinFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceLocation LOOT = new ResourceLocation(Glutland.ID, "chests/ruin");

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
        if (kind < 0.45f) return house(level, random, base);
        if (kind < 0.75f) return car(level, random, base);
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

    private static boolean house(WorldGenLevel level, RandomSource random, BlockPos base) {
        int width = 6 + random.nextInt(4);
        int depth = 6 + random.nextInt(4);
        if (!flat(level, base, width, depth)) return false;
        Block wall = random.nextBoolean() ? Blocks.BRICKS : Blocks.STONE_BRICKS;

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < depth; z++) {
                BlockPos floor = base.offset(x, -1, z);
                Block tile = random.nextFloat() < 0.7f ? Blocks.SPRUCE_PLANKS : Blocks.GRAVEL;
                level.setBlock(floor, tile.defaultBlockState(), 2);
                for (int y = -2; y >= -3; y--) {
                    BlockPos below = base.offset(x, y, z);
                    if (level.getBlockState(below).isAir()) level.setBlock(below, Blocks.COBBLESTONE.defaultBlockState(), 2);
                }
                for (int y = 0; y < 5; y++) level.setBlock(base.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);

                boolean edge = x == 0 || z == 0 || x == width - 1 || z == depth - 1;
                boolean corner = (x == 0 || x == width - 1) && (z == 0 || z == depth - 1);
                if (edge) {
                    boolean door = z == 0 && x == width / 2;
                    int height = door ? 0 : corner ? 3 + random.nextInt(2) : random.nextInt(4);
                    for (int y = 0; y < height; y++) {
                        if (y == 1 && !corner && random.nextFloat() < 0.45f) continue;
                        Block block = wall == Blocks.STONE_BRICKS && random.nextFloat() < 0.4f
                                ? Blocks.CRACKED_STONE_BRICKS : wall;
                        level.setBlock(base.offset(x, y, z), block.defaultBlockState(), 2);
                    }
                } else if (random.nextFloat() < 0.14f) {
                    Block rubble = random.nextBoolean() ? Blocks.COBBLESTONE_SLAB : Blocks.GRAVEL;
                    level.setBlock(base.offset(x, 0, z), rubble.defaultBlockState(), 2);
                }
            }
        }
        if (random.nextFloat() < 0.6f) {
            BlockPos chest = base.offset(width - 2, 0, depth - 2);
            level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 2);
            RandomizableContainerBlockEntity.setLootTable(level, random, chest, LOOT);
        }
        return true;
    }

    private static boolean car(WorldGenLevel level, RandomSource random, BlockPos base) {
        if (!flat(level, base, 5, 5)) return false;
        Direction forward = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction side = forward.getClockWise();
        Block paint = switch (random.nextInt(4)) {
            case 0 -> Blocks.WEATHERED_COPPER;
            case 1 -> Blocks.RED_TERRACOTTA;
            case 2 -> Blocks.CYAN_TERRACOTTA;
            default -> Blocks.BROWN_TERRACOTTA;
        };
        for (int length = 0; length < 5; length++) {
            for (int across = 0; across < 2; across++) {
                BlockPos at = base.relative(forward, length).relative(side, across);
                boolean wheel = length == 0 || length == 4;
                BlockState lower = (wheel ? Blocks.BLACK_CONCRETE : paint).defaultBlockState();
                level.setBlock(at, lower, 2);
                if (length >= 1 && length <= 3) {
                    Block upper = length == 2 ? paint : Blocks.IRON_BARS;
                    if (random.nextFloat() < 0.85f) level.setBlock(at.above(), upper.defaultBlockState(), 2);
                }
            }
        }
        return true;
    }

    private static boolean pole(WorldGenLevel level, RandomSource random, BlockPos base) {
        int height = 7 + random.nextInt(3);
        for (int y = 0; y < height; y++) level.setBlock(base.above(y), Blocks.SPRUCE_LOG.defaultBlockState(), 2);
        Direction arm = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        for (int step = -2; step <= 2; step++) {
            BlockPos at = base.above(height - 1).relative(arm, step);
            level.setBlock(at, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState()
                    .setValue(RotatedPillarBlock.AXIS, arm.getAxis()), 2);
            if (Math.abs(step) == 2) level.setBlock(at.below(), Blocks.CHAIN.defaultBlockState(), 2);
        }
        return true;
    }
}
