package de.nightmxre.glutland.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs last: finds doors that are stuck one block deep, mostly in the buildings of The Lost Cities.
 * Loose rubble in front of them is cleared away; where a whole floor is higher, the door moves up to it.
 */
public class DoorFeature extends Feature<NoneFeatureConfiguration> {
    /** Write without telling the neighbours, so no half of a door breaks off while it is moved. */
    private static final int QUIETLY = 2 | 16;

    public DoorFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ChunkPos chunk = new ChunkPos(context.origin());
        // Doors sit on chunk borders, and what is in front of them may only be there now.
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (BlockPos door : doors(level, chunk, chunk.x + dx, chunk.z + dz)) {
                    unbury(level, chunk, door);
                }
            }
        }
        return true;
    }

    /** Whether everything that builds has already been through this chunk. */
    private static boolean built(WorldGenLevel level, ChunkPos current, int x, int z) {
        if (x == current.x && z == current.z) return true;
        return Math.abs(x - current.x) <= 1 && Math.abs(z - current.z) <= 1
                && level.getChunk(x, z).getStatus().isOrAfter(ChunkStatus.FEATURES);
    }

    private static List<BlockPos> doors(WorldGenLevel level, ChunkPos current, int chunkX, int chunkZ) {
        List<BlockPos> found = new ArrayList<>();
        if (!built(level, current, chunkX, chunkZ)) return found;
        ChunkAccess chunk = level.getChunk(chunkX, chunkZ);
        LevelChunkSection[] sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            if (section.hasOnlyAir() || !section.maybeHas(state -> state.getBlock() instanceof DoorBlock)) continue;
            int bottom = chunk.getSectionYFromSectionIndex(i) << 4;
            for (int x = 0; x < 16; x++) {
                for (int y = 0; y < 16; y++) {
                    for (int z = 0; z < 16; z++) {
                        if (isLowerDoor(section.getBlockState(x, y, z))) {
                            found.add(new BlockPos((chunkX << 4) + x, bottom + y, (chunkZ << 4) + z));
                        }
                    }
                }
            }
        }
        return found;
    }

    private static boolean isLowerDoor(BlockState state) {
        return state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER;
    }

    private static void unbury(WorldGenLevel level, ChunkPos current, BlockPos pos) {
        BlockState door = level.getBlockState(pos);
        if (!isLowerDoor(door)) return;
        Direction facing = door.getValue(DoorBlock.FACING);
        BlockState floor = null;
        for (Direction side : new Direction[] {facing, facing.getOpposite()}) {
            BlockPos front = pos.relative(side);
            if (!built(level, current, front.getX() >> 4, front.getZ() >> 4)) continue;
            BlockState low = level.getBlockState(front);
            // A step is one full block with room above it. Anything higher is a wall.
            if (!low.isCollisionShapeFullBlock(level, front)
                    || !open(level, front.above()) || !open(level, front.above(2))) continue;
            if (loose(low)) {
                level.setBlock(front, Blocks.AIR.defaultBlockState(), 2);
                if (level.getBlockState(front.above()).is(BlockTags.LEAVES)) {
                    level.setBlock(front.above(), Blocks.AIR.defaultBlockState(), 2);
                }
            } else if (solid(level, front.relative(side.getClockWise()))
                    && solid(level, front.relative(side.getCounterClockWise()))) {
                // Wider than one block: a floor, not a crate somebody left there.
                floor = low;
            }
        }
        if (floor != null) raise(level, pos, door, floor);
    }

    private static void raise(WorldGenLevel level, BlockPos pos, BlockState door, BlockState floor) {
        BlockState upper = level.getBlockState(pos.above());
        if (!(upper.getBlock() instanceof DoorBlock) || level.getBlockState(pos.above(2)).getBlock() instanceof DoorBlock) {
            return;
        }
        level.setBlock(pos.above(2), upper, QUIETLY);
        level.setBlock(pos.above(), door, QUIETLY);
        level.setBlock(pos, floor, QUIETLY);
    }

    private static boolean solid(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).isCollisionShapeFullBlock(level, pos);
    }

    private static boolean open(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(BlockTags.LEAVES) || state.getCollisionShape(level, pos).isEmpty();
    }

    /** What rubble and the bare ground are made of. */
    private static boolean loose(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.LEAVES) || state.is(Blocks.GRAVEL)
                || state.is(Blocks.PACKED_MUD)
                || state == Ground.modBlock("wasteland_dirt", Blocks.COARSE_DIRT)
                || state == Ground.modBlock("wastelanddrydirt", Blocks.PACKED_MUD)
                || state == Ground.modBlock("wastelandgravel", Blocks.GRAVEL)
                || state == Ground.modBlock("rockydirt", Blocks.ROOTED_DIRT);
    }
}
