package de.nightmxre.glutland.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** A bare, broken tree, or a dry bush. */
public class DeadTreeFeature extends Feature<NoneFeatureConfiguration> {
    public DeadTreeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos base = Ground.surface(level, context.origin().getX(), context.origin().getZ());
        if (!Ground.isSoil(level.getBlockState(base.below()))) return false;

        if (random.nextFloat() < 0.45f) {
            if (Blocks.DEAD_BUSH.defaultBlockState().canSurvive(level, base)) {
                level.setBlock(base, Blocks.DEAD_BUSH.defaultBlockState(), 2);
            }
            return true;
        }

        BlockState wood = Ground.modBlock("molder_wood_log", Blocks.STRIPPED_SPRUCE_LOG);
        int height = 3 + random.nextInt(5);
        for (int y = 0; y < height; y++) level.setBlock(base.above(y), wood, 2);

        int branches = 1 + random.nextInt(3);
        for (int i = 0; i < branches; i++) {
            Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos tip = base.above(1 + random.nextInt(height - 1));
            int length = 1 + random.nextInt(2);
            for (int step = 0; step < length; step++) {
                tip = tip.relative(direction);
                level.setBlock(tip, wood.trySetValue(RotatedPillarBlock.AXIS, direction.getAxis()), 2);
            }
            level.setBlock(tip.above(), Ground.modBlock("molder_wood_fence", Blocks.SPRUCE_FENCE), 2);
        }
        return true;
    }
}
