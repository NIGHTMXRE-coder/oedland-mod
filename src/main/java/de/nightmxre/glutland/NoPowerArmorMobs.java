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
            "fallout_inspired_power_armor:brotherhood_t_45soldier",
            "fallout_inspired_power_armor:brotherhood_t_51",
            "fallout_inspired_power_armor:brotherhood_t_60",
            "fallout_inspired_power_armor:enclavex_01soldier",
            "fallout_inspired_power_armor:enclave_x_02soldier",
            "fallout_inspired_power_armor:enclave_x_03_soldier",
            "fallout_inspired_power_armor:enclave_ap_soldier",
            "fallout_inspired_power_armor:raider_leader",
            "fallout_inspired_power_armor:armored_raider",
            "fallout_inspired_power_armor:experienced_raider",
            "fallout_inspired_power_armor:veteran_raider",
            "fallout_inspired_power_armor:raidermaster",
            "fallout_inspired_power_armor:raiderdestroyer",
            "fallout_inspired_power_armor:frank_horrigan",
            "fallout_inspired_power_armor:frank_transform",
            "fallout_inspired_power_armor:frank_horrigan_weapon",
            "fallout_additions:brotherhood_member");

    private NoPowerArmorMobs() {
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(event.getEntity().getType());
        if (id != null && REMOVED.contains(id.toString())) {
            event.setCanceled(true);
        }
    }
}
