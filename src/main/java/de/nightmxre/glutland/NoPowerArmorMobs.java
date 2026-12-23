package de.nightmxre.glutland;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;

/**
 * Keeps everyone who walks around in power armor out of the world, wherever they would come from:
 * buildings, other mods' events or an old save. The armor itself stays as equipment.
 */
@Mod.EventBusSubscriber(modid = "glutland")
public final class NoPowerArmorMobs {
    private static final Set<String> REMOVED = Set.of(
            "brotherhood_t_45soldier", "brotherhood_t_51", "brotherhood_t_60",
            "enclavex_01soldier", "enclave_x_02soldier", "enclave_x_03_soldier", "enclave_ap_soldier",
            "raider_leader", "armored_raider", "experienced_raider", "veteran_raider", "raidermaster",
            "raiderdestroyer", "frank_horrigan", "frank_transform", "frank_horrigan_weapon");

    private NoPowerArmorMobs() {
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(event.getEntity().getType());
        if (id != null && id.getNamespace().equals("fallout_inspired_power_armor") && REMOVED.contains(id.getPath())) {
            event.setCanceled(true);
        }
    }
}
