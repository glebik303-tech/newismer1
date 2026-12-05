package dev.titanrift;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Mobs of the Titan Rift: Rift Stalker, Crystal Golem, Void Wisp. */
public final class RiftMobs {
    private RiftMobs() {}

    /** Fast melee hunter that blinks next to its target when the target keeps its distance. */
    public static class RiftStalker extends Monster {
        private int teleportCooldown = 60;

        public RiftStalker(EntityType<? extends RiftStalker> type, Level level) {
            super(type, level);
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 28.0)
                    .add(Attributes.MOVEMENT_SPEED, 0.30)
                    .add(Attributes.ATTACK_DAMAGE, 6.0)
                    .add(Attributes.ARMOR, 4.0)
                    .add(Attributes.FOLLOW_RANGE, 32.0);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
            goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public void aiStep() {
            super.aiStep();
            if (!level().isClientSide && isAlive() && level() instanceof ServerLevel server) {
                LivingEntity target = getTarget();
                if (target != null && --teleportCooldown <= 0) {
                    double d = distanceToSqr(target);
                    if (d > 36.0 && d < 1024.0) {
                        teleportCooldown = 80 + random.nextInt(60);
                        server.sendParticles(ParticleTypes.PORTAL, getX(), getY() + 1, getZ(), 20, 0.3, 0.6, 0.3, 0.1);
                        double ox = target.getX() + (random.nextDouble() - 0.5) * 6;
                        double oz = target.getZ() + (random.nextDouble() - 0.5) * 6;
                        if (randomTeleport(ox, target.getY(), oz, true)) {
                            playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0f, 0.8f);
                        }
                    } else {
                        teleportCooldown = 20;
                    }
                }
            }
        }

        @Override protected SoundEvent getAmbientSound() { return SoundEvents.ENDERMAN_AMBIENT; }
        @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ENDERMAN_HURT; }
        @Override protected SoundEvent getDeathSound() { return SoundEvents.ENDERMAN_DEATH; }
    }

    /** Slow, extremely tough mini-boss. Its blows launch targets into the air. */
    public static class CrystalGolem extends Monster {
        public CrystalGolem(EntityType<? extends CrystalGolem> type, Level level) {
            super(type, level);
            this.xpReward = 30;
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 90.0)
                    .add(Attributes.MOVEMENT_SPEED, 0.23)
                    .add(Attributes.ATTACK_DAMAGE, 14.0)
                    .add(Attributes.ARMOR, 8.0)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
                    .add(Attributes.FOLLOW_RANGE, 28.0);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6));
            goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0f));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public boolean doHurtTarget(Entity target) {
            boolean hit = super.doHurtTarget(target);
            if (hit && target instanceof LivingEntity living) {
                living.push(0.0, 0.7, 0.0);
                living.hurtMarked = true;
            }
            return hit;
        }

        @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.IRON_GOLEM_HURT; }
        @Override protected SoundEvent getDeathSound() { return SoundEvents.IRON_GOLEM_DEATH; }
        @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.IRON_GOLEM_STEP, 1.0f, 1.0f); }
    }

    /** Flying caster: keeps its distance and fires a slowing "rift beam" (hitscan). */
    public static class VoidWisp extends Monster {
        public VoidWisp(EntityType<? extends VoidWisp> type, Level level) {
            super(type, level);
            this.moveControl = new FlyingMoveControl(this, 20, true);
            this.setNoGravity(true);
            this.xpReward = 8;
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 16.0)
                    .add(Attributes.MOVEMENT_SPEED, 0.3)
                    .add(Attributes.FLYING_SPEED, 0.6)
                    .add(Attributes.FOLLOW_RANGE, 32.0);
        }

        @Override
        protected PathNavigation createNavigation(Level level) {
            FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
            nav.setCanOpenDoors(false);
            nav.setCanFloat(true);
            nav.setCanPassDoors(true);
            return nav;
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(1, new BeamGoal(this));
            goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 1.0));
            goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
            targetSelector.addGoal(1, new HurtByTargetGoal(this));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override public boolean causeFallDamage(float dist, float mult, DamageSource src) { return false; }
        @Override protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}
        @Override protected SoundEvent getAmbientSound() { return SoundEvents.VEX_AMBIENT; }
        @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.VEX_HURT; }
        @Override protected SoundEvent getDeathSound() { return SoundEvents.VEX_DEATH; }

        private static class BeamGoal extends Goal {
            private final VoidWisp wisp;
            private int cooldown = 30;

            BeamGoal(VoidWisp wisp) {
                this.wisp = wisp;
                setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
            }

            @Override public boolean canUse() {
                LivingEntity t = wisp.getTarget();
                return t != null && t.isAlive();
            }

            @Override public boolean requiresUpdateEveryTick() { return true; }

            @Override public void tick() {
                LivingEntity t = wisp.getTarget();
                if (t == null) return;
                wisp.getLookControl().setLookAt(t, 30.0f, 30.0f);
                double d = wisp.distanceToSqr(t);
                if (d > 144.0) {
                    wisp.getNavigation().moveTo(t, 1.0);
                } else if (d < 36.0) {
                    wisp.getNavigation().moveTo(wisp.getX() + (wisp.getX() - t.getX()), wisp.getY() + 1.5, wisp.getZ() + (wisp.getZ() - t.getZ()), 1.0);
                } else {
                    wisp.getNavigation().stop();
                }
                if (--cooldown <= 0 && d < 1024.0 && wisp.hasLineOfSight(t) && wisp.level() instanceof ServerLevel server) {
                    cooldown = 50;
                    Vec3 from = wisp.getEyePosition();
                    Vec3 to = t.getEyePosition();
                    Vec3 step = to.subtract(from).scale(1.0 / 10.0);
                    for (int i = 1; i <= 10; i++) {
                        Vec3 p = from.add(step.scale(i));
                        server.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                    }
                    t.hurt(wisp.damageSources().indirectMagic(wisp, wisp), 4.0f);
                    t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), wisp);
                    wisp.playSound(SoundEvents.EVOKER_CAST_SPELL, 1.0f, 1.2f);
                }
            }
        }
    }
}
