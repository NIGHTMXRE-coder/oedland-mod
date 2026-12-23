package de.nightmxre.glutland.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Runs once per chunk: drains seas and rivers down to a few toxic pools, removes snow and ice,
 * cracks the ground open into dry earth and lays the remains of old highways.
 */
public class SurfaceFeature extends Feature<NoneFeatureConfiguration> {
    /** Water at or below this height stays behind as pools in the deep basins. */
    private static final int POOL_LEVEL = 48;
    private static final int ROAD_SPACING = 384;

    public SurfaceFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ChunkPos chunk = new ChunkPos(context.origin());
        long seed = level.getSeed();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
            for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                drain(level, pos, x, z);
                pos.set(x, Ground.surface(level, x, z).getY() - 1, z);
                BlockState state = level.getBlockState(pos);
                while (pos.getY() > level.getMinBuildHeight() && removable(state, pos.getY())) {
                    if (!state.isAir()) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    pos.move(0, -1, 0);
                    state = level.getBlockState(pos);
                }
                if (!state.getFluidState().isEmpty()) continue;

                if (isRoad(seed, x, z)) {
                    if (Ground.isSoil(state)) level.setBlock(pos, road(seed, x, z), 2);
                } else if (replaceable(state, pos.getY())) {
                    level.setBlock(pos, earth(seed, x, z), 2);
                }
            }
        }

        // A chunk generated later can spill ice and water into its finished neighbours, so sweep those again.
        for (int dx = -16; dx < 32; dx++) {
            for (int dz = -16; dz < 32; dz++) {
                if (dx >= 0 && dx < 16 && dz >= 0 && dz < 16) continue;
                drain(level, pos, chunk.getMinBlockX() + dx, chunk.getMinBlockZ() + dz);
            }
        }
        return true;
    }

    /** Takes out all water and ice above the pool level, also under overhangs and in mid-air. */
    private static void drain(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z) {
        for (int y = Ground.surface(level, x, z).getY() - 1; y > POOL_LEVEL; y--) {
            BlockState state = level.getBlockState(pos.set(x, y, z));
            if (state.isAir()) continue;
            if (wet(state) || state.is(BlockTags.ICE) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.POWDER_SNOW)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            } else if (state.hasProperty(BlockStateProperties.WATERLOGGED)
                    && state.getValue(BlockStateProperties.WATERLOGGED)) {
                level.setBlock(pos, state.setValue(BlockStateProperties.WATERLOGGED, false), 2);
            }
        }
    }

    private static boolean wet(BlockState state) {
        return state.is(Blocks.WATER) || state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT)
                || state.is(Blocks.SEAGRASS) || state.is(Blocks.TALL_SEAGRASS) || state.is(Blocks.BUBBLE_COLUMN);
    }

    private static boolean removable(BlockState state, int y) {
        if (state.isAir()) return true;
        if (state.getFluidState().is(FluidTags.LAVA)) return false;
        if (wet(state)) return y > POOL_LEVEL;
        return state.canBeReplaced() || state.is(BlockTags.ICE) || state.is(BlockTags.SNOW)
                || state.is(BlockTags.LEAVES) || state.is(BlockTags.FLOWERS) || state.is(BlockTags.CORALS)
                || state.is(BlockTags.WALL_CORALS) || state.is(Blocks.LILY_PAD) || state.is(Blocks.SUGAR_CANE);
    }

    private static boolean replaceable(BlockState state, int y) {
        if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.PODZOL)
                || state.is(Blocks.MYCELIUM) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.MUD) || state.is(Blocks.CLAY) || state.is(BlockTags.CORAL_BLOCKS)) {
            return true;
        }
        // Former sea beds; desert sand above sea level stays sand.
        return y < 62 && (state.is(Blocks.SAND) || state.is(Blocks.GRAVEL));
    }

    private static BlockState earth(long seed, int x, int z) {
        float n = Ground.noise(seed, x, z, 11) * 0.75f + Ground.noise(seed + 7, x, z, 3) * 0.25f;
        if (n < 0.28f) return Ground.modBlock("wastelandgravel", Blocks.GRAVEL);
        if (n < 0.62f) return Ground.modBlock("wasteland_dirt", Blocks.COARSE_DIRT);
        if (n < 0.74f) return Ground.modBlock("rockydirt", Blocks.ROOTED_DIRT);
        return Ground.modBlock("wastelanddrydirt", Blocks.PACKED_MUD);
    }

    private static int roadOffset(long seed, int along) {
        return Math.round((Ground.noise(seed + 31, along, 0, 96) - 0.5f) * 24f);
    }

    private static boolean isRoad(long seed, int x, int z) {
        return Math.floorMod(z + roadOffset(seed, x), ROAD_SPACING) < 7
                || Math.floorMod(x + roadOffset(seed + 1, z), ROAD_SPACING) < 7;
    }

    private static BlockState road(long seed, int x, int z) {
        float wear = Ground.value(seed + 53, x, z);
        if (wear < 0.14f) return Ground.modBlock("wastelandgravel", Blocks.GRAVEL);
        boolean alongX = Math.floorMod(z + roadOffset(seed, x), ROAD_SPACING) == 3;
        boolean alongZ = Math.floorMod(x + roadOffset(seed + 1, z), ROAD_SPACING) == 3;
        if ((alongX && Math.floorMod(x, 6) < 3) || (alongZ && Math.floorMod(z, 6) < 3)) {
            return Ground.modBlock("wasteland_road_yellow", Blocks.YELLOW_TERRACOTTA);
        }
        return Ground.modBlock("wasteland_road_block", Blocks.CYAN_TERRACOTTA);
    }
}
