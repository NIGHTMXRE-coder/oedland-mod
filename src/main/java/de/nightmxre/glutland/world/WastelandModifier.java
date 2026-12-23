package de.nightmxre.glutland.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Strips the green out of a biome: vanilla plants, snow, springs, animals and monsters go,
 * the colours turn to dust, and the wasteland features are appended.
 * Only vanilla entries are removed, so other mods keep what they add.
 */
public record WastelandModifier(HolderSet<Biome> biomes, HolderSet<PlacedFeature> features) implements BiomeModifier {
    public static final Codec<WastelandModifier> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(WastelandModifier::biomes),
            PlacedFeature.LIST_CODEC.fieldOf("features").forGetter(WastelandModifier::features)
    ).apply(instance, WastelandModifier::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.AFTER_EVERYTHING || !biomes.contains(biome)) return;

        var effects = builder.getSpecialEffects();
        effects.skyColor(0xA89470);
        effects.fogColor(0xB09A72);
        effects.waterColor(0x6B7038);
        effects.waterFogColor(0x2C2F14);
        effects.grassColorOverride(0x8A7648);
        effects.foliageColorOverride(0x74603C);

        builder.getClimateSettings().setHasPrecipitation(false);

        var generation = builder.getGenerationSettings();
        generation.getFeatures(GenerationStep.Decoration.VEGETAL_DECORATION).removeIf(WastelandModifier::isVanilla);
        generation.getFeatures(GenerationStep.Decoration.TOP_LAYER_MODIFICATION).removeIf(WastelandModifier::isVanilla);
        generation.getFeatures(GenerationStep.Decoration.FLUID_SPRINGS).removeIf(holder -> holder.unwrapKey()
                .map(key -> key.location().getPath().equals("spring_water")).orElse(false));
        features.forEach(feature -> generation.getFeatures(GenerationStep.Decoration.TOP_LAYER_MODIFICATION).add(feature));

        // Icebergs and ice spikes would be left hanging over the dried out seas.
        for (GenerationStep.Decoration step : new GenerationStep.Decoration[] {
                GenerationStep.Decoration.LOCAL_MODIFICATIONS, GenerationStep.Decoration.SURFACE_STRUCTURES}) {
            builder.getGenerationSettings().getFeatures(step).removeIf(feature -> feature.unwrapKey()
                    .map(key -> key.location().getNamespace().equals("minecraft")
                            && (key.location().getPath().startsWith("ice") || key.location().getPath().equals("blue_ice")))
                    .orElse(false));
        }
        for (MobCategory category : new MobCategory[] {MobCategory.CREATURE, MobCategory.MONSTER}) {
            builder.getMobSpawnSettings().getSpawner(category).removeIf(spawn -> {
                ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(spawn.type);
                return id != null && id.getNamespace().equals("minecraft");
            });
        }
    }

    private static boolean isVanilla(Holder<PlacedFeature> feature) {
        return feature.unwrapKey().map(key -> key.location().getNamespace().equals("minecraft")).orElse(false);
    }

    @Override
    public Codec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}
