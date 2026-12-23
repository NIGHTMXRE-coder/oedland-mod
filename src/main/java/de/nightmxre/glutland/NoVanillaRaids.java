package de.nightmxre.glutland;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Pillager patrols and phantoms come from their own spawners, not from the biome, so they would still
 * turn up in the wasteland.
 */
@Mod.EventBusSubscriber(modid = "glutland")
public final class NoVanillaRaids {
    private NoVanillaRaids() {
    }

    @SubscribeEvent
    public static void onSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (event.getLevel().getLevel().dimension() != Level.OVERWORLD) return;
        boolean patrol = event.getSpawnType() == MobSpawnType.PATROL;
        boolean phantom = event.getSpawnType() == MobSpawnType.NATURAL
                && event.getEntity().getType() == EntityType.PHANTOM;
        if (patrol || phantom) event.setSpawnCancelled(true);
    }
}
