package de.nightmxre.glutland;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;

/** Fallout Additions' monsters only fight back once hit. Here they attack on sight and hit harder. */
@Mod.EventBusSubscriber(modid = "glutland")
public final class HostileCreatures {
    /** Entity id, attack damage. */
    private static final Map<String, Double> MONSTERS = Map.of(
            "fallout_additions:super_mutant", 6.0,
            "fallout_additions:super_mutant_heavy", 8.0,
            "fallout_additions:super_mutant_minigun", 8.0,
            "fallout_additions:nightstalker", 4.0,
            "fallout_additions:mirelurk", 5.0);

    private HostileCreatures() {
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)) return;
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        Double damage = id == null ? null : MONSTERS.get(id.toString());
        if (damage == null) return;

        mob.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(mob, Player.class, true));
        AttributeInstance attack = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) attack.setBaseValue(damage);
    }
}
