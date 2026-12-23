package de.nightmxre.glutland.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.registries.ForgeRegistries;

/** Shared helpers for the wasteland features. */
final class Ground {
    static final String WASTELANDS = "fallout_wastelands_";
    private static final TagKey<Block> SOIL = TagKey.create(Registries.BLOCK, new ResourceLocation("glutland", "soil"));

    static BlockPos surface(WorldGenLevel level, int x, int z) {
        return new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), z);
    }

    static boolean isSoil(BlockState state) {
        return state.is(SOIL);
    }

    /** A block of the installed wasteland mod, or the vanilla stand-in if it is missing. */
    static BlockState modBlock(String name, Block fallback) {
        ResourceLocation id = new ResourceLocation(WASTELANDS, name);
        return ForgeRegistries.BLOCKS.containsKey(id)
                ? ForgeRegistries.BLOCKS.getValue(id).defaultBlockState() : fallback.defaultBlockState();
    }

    /** A block of another installed mod, or null if it is missing. */
    static BlockState optionalBlock(String id) {
        ResourceLocation key = new ResourceLocation(id);
        return ForgeRegistries.BLOCKS.containsKey(key) ? ForgeRegistries.BLOCKS.getValue(key).defaultBlockState() : null;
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
