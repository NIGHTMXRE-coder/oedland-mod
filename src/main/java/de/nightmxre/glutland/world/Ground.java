package de.nightmxre.glutland.world;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Shared helpers for the wasteland features. */
final class Ground {
    static BlockPos surface(WorldGenLevel level, int x, int z) {
        return new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), z);
    }

    static boolean isSoil(BlockState state) {
        return state.is(Blocks.COARSE_DIRT) || state.is(Blocks.PACKED_MUD) || state.is(Blocks.GRAVEL)
                || state.is(Blocks.ROOTED_DIRT) || state.is(Blocks.BROWN_TERRACOTTA) || state.is(Blocks.SAND)
                || state.is(Blocks.RED_SAND) || state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.STONE) || state.is(Blocks.TERRACOTTA);
    }

    /** Smooth value noise in 0..1, identical across chunk borders. */
    static float noise(long seed, int x, int z, int scale) {
        int cellX = Math.floorDiv(x, scale);
        int cellZ = Math.floorDiv(z, scale);
        float fx = (float) Mth.smoothstep(Math.floorMod(x, scale) / (float) scale);
        float fz = (float) Mth.smoothstep(Math.floorMod(z, scale) / (float) scale);
        return (float) Mth.lerp2(fx, fz, value(seed, cellX, cellZ), value(seed, cellX + 1, cellZ),
                value(seed, cellX, cellZ + 1), value(seed, cellX + 1, cellZ + 1));
    }

    static float value(long seed, int x, int z) {
        long h = seed ^ (x * 341873128712L) ^ (z * 132897987541L);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return ((h ^ (h >>> 31)) >>> 40) / (float) (1 << 24);
    }
}
