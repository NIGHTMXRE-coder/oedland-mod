package de.nightmxre.glutland;

import de.nightmxre.glutland.net.Network;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class Focus {
    public static final int MAX = 100;
    private static final int COST = 40;
    private static final int DURATION = 80;

    public static int points(Player player) {
        CompoundTag data = player.getPersistentData();
        return data.contains("GlutlandFocus") ? data.getInt("GlutlandFocus") : MAX;
    }

    public static void setPoints(Player player, int value) {
        player.getPersistentData().putInt("GlutlandFocus", Math.max(0, Math.min(MAX, value)));
    }

    public static void activate(ServerPlayer player) {
        if (player.isSpectator() || points(player) < COST) return;
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        LivingEntity best = null;
        double bestDot = 0.9;
        for (Monster mob : player.level().getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(30.0))) {
            if (!mob.isAlive() || !player.hasLineOfSight(mob)) continue;
            double dot = mob.getEyePosition().subtract(eye).normalize().dot(look);
            if (dot > bestDot) {
                bestDot = dot;
                best = mob;
            }
        }
        if (best == null) return;
        setPoints(player, points(player) - COST);
        best.addEffect(new MobEffectInstance(MobEffects.GLOWING, DURATION, 0, false, false));
        best.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, DURATION, 3, false, false));
        player.getPersistentData().putUUID("GlutlandTarget", best.getUUID());
        player.getPersistentData().putLong("GlutlandUntil", player.level().getGameTime() + DURATION);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.6f, 1.8f);
        Network.sendAim(player, best.getId());
        Network.sync(player);
    }

    public static float damageFactor(Player attacker, LivingEntity victim) {
        CompoundTag data = attacker.getPersistentData();
        if (!data.hasUUID("GlutlandTarget")) return 1f;
        if (!data.getUUID("GlutlandTarget").equals(victim.getUUID())) return 1f;
        if (attacker.level().getGameTime() > data.getLong("GlutlandUntil")) return 1f;
        return 1f + Config.FOCUS_BONUS.get().floatValue();
    }
}
