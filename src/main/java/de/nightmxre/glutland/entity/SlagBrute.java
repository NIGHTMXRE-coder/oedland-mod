package de.nightmxre.glutland.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Huge slag-crusted brute: roars, pauses, then charges in a straight line. */
public class SlagBrute extends Monster {
    private static final EntityDataAccessor<Boolean> CHARGING =
            SynchedEntityData.defineId(SlagBrute.class, EntityDataSerializers.BOOLEAN);

    private int cooldown = 100;
    private int windup;
    private int running;
    private Vec3 direction = Vec3.ZERO;

    public SlagBrute(EntityType<? extends SlagBrute> type, Level level) {
        super(type, level);
        setMaxUpStep(1.0f);
        xpReward = 40;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 140.0)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ARMOR, 10.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CHARGING, false);
    }

    public boolean isCharging() {
        return entityData.get(CHARGING);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = getTarget();
        if (windup > 0) {
            getNavigation().stop();
            if (target != null) getLookControl().setLookAt(target, 30f, 30f);
            if (--windup == 0 && target != null) {
                Vec3 to = target.position().subtract(position());
                direction = new Vec3(to.x, 0, to.z).normalize();
                running = 25;
            }
        } else if (running > 0) {
            running--;
            getNavigation().stop();
            setDeltaMovement(direction.x * 0.7, getDeltaMovement().y, direction.z * 0.7);
            setYRot((float) (Math.toDegrees(Math.atan2(direction.z, direction.x)) - 90.0));
            yBodyRot = getYRot();
            ((ServerLevel) level()).sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.2, getZ(), 3, 0.5, 0.1, 0.5, 0);
            for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(0.4))) {
                if (doHurtTarget(player)) {
                    player.push(direction.x * 1.4, 0.5, direction.z * 1.4);
                    player.hurtMarked = true;
                    running = 0;
                }
            }
            if (horizontalCollision) running = 0;
        } else if (cooldown > 0) {
            cooldown--;
        } else if (target != null && onGround() && hasLineOfSight(target)) {
            double distance = distanceTo(target);
            if (distance > 6 && distance < 18) {
                windup = 20;
                cooldown = 160;
                playSound(SoundEvents.RAVAGER_ROAR, 1.6f, 0.7f);
            }
        }
        entityData.set(CHARGING, windup > 0 || running > 0);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.RAVAGER_AMBIENT; }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.RAVAGER_HURT; }
    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }
    @Override
    public float getVoicePitch() { return super.getVoicePitch() * 0.6f; }
}
