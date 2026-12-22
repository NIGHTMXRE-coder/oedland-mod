package de.nightmxre.glutland;

import de.nightmxre.glutland.item.FrameArmorItem;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public final class Radiation {
    public static final float MAX = 1000f;
    private static final String KEY = "GlutlandRads";
    private static final UUID HEALTH_ID = UUID.fromString("6f1c2a54-8a0e-4c39-9b4f-0b8d3f6a2e11");

    public static float get(Player player) {
        return player.getPersistentData().getFloat(KEY);
    }

    public static void set(Player player, float value) {
        player.getPersistentData().putFloat(KEY, Mth.clamp(value, 0f, MAX));
    }

    /** Adds radiation, reduced by protection. */
    public static void expose(Player player, float amount) {
        if (player.isCreative() || player.isSpectator()) return;
        float factor = Config.RADIATION.get().floatValue();
        if (player.hasEffect(Registry.RAD_SHIELD.get())) factor *= 0.4f;
        if (FrameArmorItem.isPowered(player)) factor *= 0.2f;
        set(player, get(player) + amount * factor);
    }

    /** Radiation from the surroundings, per second. */
    public static float ambient(Player player) {
        float rate = 0f;
        BlockPos origin = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-4, -2, -4), origin.offset(4, 2, 4))) {
            if (player.level().getBlockState(pos).is(Registry.TOXIC_BARREL.get())) {
                double distance = Math.sqrt(pos.distSqr(origin));
                rate += (float) Math.max(0.0, 6.0 - distance);
            }
        }
        if (player.isInWater()) rate += 1.5f;
        rate += 4f * player.level().getEntities(Registry.GLOW_HUSK.get(), player.getBoundingBox().inflate(5.0),
                e -> e.isAlive()).size();
        return rate;
    }

    public static void applyHealthPenalty(Player player) {
        AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
        if (health == null) return;
        double penalty = -Math.floor(get(player) / MAX * 16.0);
        AttributeModifier current = health.getModifier(HEALTH_ID);
        if (current != null && current.getAmount() == penalty) return;
        if (current != null) health.removeModifier(HEALTH_ID);
        if (penalty < 0) {
            health.addTransientModifier(new AttributeModifier(HEALTH_ID, "glutland_radiation", penalty,
                    AttributeModifier.Operation.ADDITION));
        }
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }
}
