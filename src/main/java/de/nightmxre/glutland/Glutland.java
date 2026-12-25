package de.nightmxre.glutland;

import com.mojang.serialization.Codec;
import de.nightmxre.glutland.world.DeadTreeFeature;
import de.nightmxre.glutland.world.DoorFeature;
import de.nightmxre.glutland.world.RuinFeature;
import de.nightmxre.glutland.world.SurfaceFeature;
import de.nightmxre.glutland.world.WastelandModifier;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(Glutland.ID)
public class Glutland {
    public static final String ID = "glutland";

    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, ID);
    private static final DeferredRegister<Codec<? extends BiomeModifier>> BIOME_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, ID);
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ID);

    private static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, ID);
    public static final RegistryObject<SimpleParticleType> DUST_SPECK =
            PARTICLES.register("dust_speck", () -> new SimpleParticleType(false));

    public Glutland() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        FEATURES.register("surface", () -> new SurfaceFeature(NoneFeatureConfiguration.CODEC));
        FEATURES.register("dead_tree", () -> new DeadTreeFeature(NoneFeatureConfiguration.CODEC));
        FEATURES.register("ruin", () -> new RuinFeature(NoneFeatureConfiguration.CODEC));
        FEATURES.register("doors", () -> new DoorFeature(NoneFeatureConfiguration.CODEC));
        BIOME_MODIFIERS.register("wasteland", () -> WastelandModifier.CODEC);
        LOOT.register("add_loot", () -> AddLootModifier.CODEC);
        FEATURES.register(bus);
        BIOME_MODIFIERS.register(bus);
        LOOT.register(bus);
        PARTICLES.register(bus);
        bus.addListener((InterModEnqueueEvent event) -> Cities.askForLostCities());
    }
}
