package de.nightmxre.glutland;

import de.nightmxre.glutland.entity.Husk;
import de.nightmxre.glutland.entity.RustTick;
import de.nightmxre.glutland.entity.SlagBrute;
import de.nightmxre.glutland.item.FrameArmorItem;
import de.nightmxre.glutland.net.Network;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class CommonEvents {

    @Mod.EventBusSubscriber(modid = Glutland.ID)
    public static final class Game {
        @SubscribeEvent
        public static void playerTick(TickEvent.PlayerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
            FrameArmorItem.tick(player);
            boolean geiger = player.getMainHandItem().is(Registry.GEIGER.get())
                    || player.getOffhandItem().is(Registry.GEIGER.get());
            if (geiger) {
                float rate = player.getPersistentData().getFloat("GlutlandRate");
                if (rate > 0 && player.getRandom().nextFloat() < Math.min(0.8f, rate / 12f)) {
                    player.playNotifySound(SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.35f, 2.0f);
                }
            }
            if (player.tickCount % 20 != 0) return;
            float rate = Radiation.ambient(player);
            player.getPersistentData().putFloat("GlutlandRate", rate);
            if (rate > 0) Radiation.expose(player, rate);
            Radiation.applyHealthPenalty(player);
            Focus.setPoints(player, Focus.points(player) + 4);
            Network.sync(player);
        }

        @SubscribeEvent
        public static void hurt(LivingHurtEvent event) {
            if (event.getSource().getEntity() instanceof Player attacker && !attacker.level().isClientSide) {
                event.setAmount(event.getAmount() * Focus.damageFactor(attacker, event.getEntity()));
            }
        }

        @SubscribeEvent
        public static void fall(LivingFallEvent event) {
            if (event.getEntity() instanceof Player player && FrameArmorItem.isPowered(player)) {
                event.setCanceled(true);
            }
        }
    }

    @Mod.EventBusSubscriber(modid = Glutland.ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Setup {
        @SubscribeEvent
        public static void attributes(EntityAttributeCreationEvent event) {
            event.put(Registry.HUSK.get(), Husk.attributes(24, 4, 0.29).build());
            event.put(Registry.GLOW_HUSK.get(), Husk.attributes(40, 6, 0.27).build());
            event.put(Registry.TICK.get(), RustTick.attributes().build());
            event.put(Registry.BRUTE.get(), SlagBrute.attributes().build());
        }

        @SubscribeEvent
        public static void spawns(SpawnPlacementRegisterEvent event) {
            event.register(Registry.HUSK.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkAnyLightMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
            event.register(Registry.GLOW_HUSK.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
            event.register(Registry.TICK.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
            event.register(Registry.BRUTE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        }
    }
}
