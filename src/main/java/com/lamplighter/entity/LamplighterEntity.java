package com.lamplighter.entity;

import com.lamplighter.Config;
import com.lamplighter.entity.goal.LamplighterExtinguishTorchGoal;
import com.lamplighter.entity.goal.LamplighterHuntGoal;
import com.lamplighter.entity.goal.LamplighterStalkGoal;
import com.lamplighter.registry.ModBlocks;
import com.lamplighter.registry.ModItems;
import com.lamplighter.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class LamplighterEntity extends Monster implements GeoEntity {
    public static final int PHASE_STALK = 0;
    public static final int PHASE_EXTINGUISH = 1;
    public static final int PHASE_LURE = 2;
    public static final int PHASE_HUNT = 3;

    private static final EntityDataAccessor<Integer> DATA_PHASE =
            SynchedEntityData.defineId(LamplighterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STOLEN_LIGHT =
            SynchedEntityData.defineId(LamplighterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FROZEN =
            SynchedEntityData.defineId(LamplighterEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_ATTACK_TICKS =
            SynchedEntityData.defineId(LamplighterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_DYING =
            SynchedEntityData.defineId(LamplighterEntity.class, EntityDataSerializers.BOOLEAN);

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.lamplighter.idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("animation.lamplighter.walk");
    private static final RawAnimation FREEZE_ANIM = RawAnimation.begin().thenLoop("animation.lamplighter.freeze");
    private static final RawAnimation HUNT_ANIM = RawAnimation.begin().thenLoop("animation.lamplighter.hunt");
    private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("animation.lamplighter.attack");
    private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("animation.lamplighter.death");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int stunTicks = 0;
    private int stareTicks = 0;
    private int huntCooldown = 0;
    private int customDeathTicks = 0;
    private boolean pickaxeDropped = false;

    public LamplighterEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 55;
        this.setMaxUpStep(1.25F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.FOLLOW_RANGE, 36.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_PHASE, PHASE_STALK);
        this.entityData.define(DATA_STOLEN_LIGHT, 0);
        this.entityData.define(DATA_FROZEN, false);
        this.entityData.define(DATA_ATTACK_TICKS, 0);
        this.entityData.define(DATA_DYING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LamplighterHuntGoal(this));
        this.goalSelector.addGoal(2, new LamplighterExtinguishTorchGoal(this));
        this.goalSelector.addGoal(3, new LamplighterStalkGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    public int getPhase() { return this.entityData.get(DATA_PHASE); }
    public void setPhase(int phase) { this.entityData.set(DATA_PHASE, phase); }
    public int getStolenLight() { return this.entityData.get(DATA_STOLEN_LIGHT); }
    public void addStolenLight() { this.entityData.set(DATA_STOLEN_LIGHT, Math.min(12, getStolenLight() + 1)); }
    public boolean isFrozen() { return this.entityData.get(DATA_FROZEN); }
    public void setFrozen(boolean frozen) { this.entityData.set(DATA_FROZEN, frozen); }
    public boolean isStunned() { return this.stunTicks > 0; }
    public boolean isCustomDying() { return this.entityData.get(DATA_DYING); }

    @Override
    public boolean doHurtTarget(Entity target) {
        this.entityData.set(DATA_ATTACK_TICKS, 14);
        this.playSound(SoundEvents.ANVIL_LAND, 0.65F, 0.6F);
        return super.doHurtTarget(target);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!this.level().isClientSide) {
            this.entityData.set(DATA_DYING, true);
            this.getNavigation().stop();
            this.level().playSound(null, this.blockPosition(), ModSounds.ENTITY_HUNT.get(), SoundSource.HOSTILE, 1.8F, 0.5F);
        }
    }

    @Override
    protected void tickDeath() {
        // Custom 60-tick (3s) death: shadow hands erupt from below and drag him underground!
        this.customDeathTicks++;
        if (this.level() instanceof ServerLevel serverLevel) {
            BlockState below = serverLevel.getBlockState(this.blockPosition().below());
            if (!below.isAir() && this.customDeathTicks % 2 == 0) {
                serverLevel.sendParticles(
                        new BlockParticleOption(ParticleTypes.BLOCK, below),
                        this.getX(), this.getY() + 0.1D, this.getZ(),
                        10, 0.55D, 0.1D, 0.55D, 0.12D
                );
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
                        this.getX(), this.getY() + 0.2D, this.getZ(),
                        4, 0.4D, 0.2D, 0.4D, 0.02D);
            }

            // At tick 48, his massive pickaxe flies UP out of the place where he was dragged under!
            if (this.customDeathTicks >= 48 && !this.pickaxeDropped) {
                this.pickaxeDropped = true;
                ItemEntity dropped = new ItemEntity(
                        serverLevel,
                        this.getX(),
                        this.getY() + 0.35D,
                        this.getZ(),
                        new ItemStack(ModItems.RUSTED_PICKAXE.get())
                );
                double vx = (this.random.nextDouble() - 0.5D) * 0.16D;
                double vz = (this.random.nextDouble() - 0.5D) * 0.16D;
                dropped.setDeltaMovement(vx, 0.52D, vz);
                serverLevel.addFreshEntity(dropped);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.ANVIL_FALL, SoundSource.HOSTILE, 1.2F, 0.85F);
            }
        }

        if (this.customDeathTicks >= 60 && !this.level().isClientSide()) {
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    public void triggerHunt(LivingEntity target) {
        if (this.isStunned() || this.huntCooldown > 0 || this.isCustomDying()) return;
        this.setPhase(PHASE_HUNT);
        this.setTarget(target);
        this.setFrozen(false);
        this.playSound(ModSounds.ENTITY_HUNT.get(), 1.6F, 0.85F);
    }

    public void stunByBell(Player player, int durationTicks) {
        this.stunTicks = durationTicks;
        this.huntCooldown = durationTicks + 100;
        this.setPhase(PHASE_STALK);
        this.setTarget(null);
        this.setFrozen(true);
        Vec3 away = this.position().subtract(player.position()).normalize().scale(0.85D);
        this.setDeltaMovement(away.x, 0.2D, away.z);
    }

    public boolean isNearSaltTorch(BlockPos pos) {
        int radius = Config.SALT_TORCH_SAFE_RADIUS.get();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx += 2) {
            for (int dy = -2; dy <= 3; dy++) {
                for (int dz = -radius; dz <= radius; dz += 2) {
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (this.level().getBlockState(cursor).is(ModBlocks.SALT_TORCH.get())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean isPlayerLookingAtMe(Player player) {
        Vec3 look = player.getViewVector(1.0F).normalize();
        Vec3 toEntity = new Vec3(
                this.getX() - player.getX(),
                this.getEyeY() - player.getEyeY(),
                this.getZ() - player.getZ()
        );
        double dist = toEntity.length();
        double dot = look.dot(toEntity.normalize());
        return dot > 1.0D - 0.08D / Math.max(dist * 0.15D, 0.5D) && player.hasLineOfSight(this);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isCustomDying()) return;

        if (!this.level().isClientSide) {
            int atk = this.entityData.get(DATA_ATTACK_TICKS);
            if (atk > 0) this.entityData.set(DATA_ATTACK_TICKS, atk - 1);

            if (this.stunTicks > 0) {
                this.stunTicks--;
                this.getNavigation().stop();
                return;
            }
            if (this.huntCooldown > 0) this.huntCooldown--;

            Player nearest = this.level().getNearestPlayer(this, 24.0D);
            if (nearest != null && !nearest.isCreative() && !nearest.isSpectator()) {
                double dist = this.distanceTo(nearest);
                boolean lookedAt = isPlayerLookingAtMe(nearest);
                if (this.getPhase() == PHASE_STALK && lookedAt && dist > 6.5D) {
                    this.setFrozen(true);
                    this.getNavigation().stop();
                    this.stareTicks++;
                } else {
                    this.setFrozen(false);
                    if (lookedAt && dist <= 6.5D) this.stareTicks += 3;
                    else if (this.stareTicks > 0) this.stareTicks--;
                }

                int lightLevel = this.level().getMaxLocalRawBrightness(nearest.blockPosition());
                if ((this.stareTicks > 50 || (lightLevel <= 2 && dist < 9.0D)) && !isNearSaltTorch(nearest.blockPosition())) {
                    triggerHunt(nearest);
                }

                if (this.getPhase() == PHASE_HUNT && dist < 12.0D) {
                    nearest.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
                }
            } else {
                this.setFrozen(false);
                if (this.getPhase() == PHASE_HUNT) {
                    this.setPhase(PHASE_STALK);
                    this.setTarget(null);
                }
            }

            if (isNearSaltTorch(this.blockPosition())) {
                this.setPhase(PHASE_STALK);
                this.setTarget(null);
            }
        } else if (this.getDeltaMovement().horizontalDistanceSqr() > 0.001D && this.random.nextFloat() < 0.35F) {
            // Subtle spark/dust trail where the pickaxe and lantern drag on the floor!
            this.level().addParticle(ParticleTypes.SMOKE,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 1.1D,
                    this.getY() + 0.08D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 1.1D,
                    0.0D, 0.02D, 0.0D);
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(ModSounds.ENTITY_STEP.get(), 0.7F, 0.8F + this.random.nextFloat() * 0.2F);
    }

    @Override
    protected SoundEvent getAmbientSound() { return ModSounds.ENTITY_HUM.get(); }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return ModSounds.LANTERN_CLICK.get(); }

    @Override
    protected SoundEvent getDeathSound() { return ModSounds.TORCH_SNUFF.get(); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Phase", getPhase());
        tag.putInt("StolenLight", getStolenLight());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setPhase(tag.getInt("Phase"));
        this.entityData.set(DATA_STOLEN_LIGHT, tag.getInt("StolenLight"));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main_controller", 4, state -> {
            if (this.isCustomDying()) {
                return state.setAndContinue(DEATH_ANIM);
            }
            if (this.entityData.get(DATA_ATTACK_TICKS) > 0) {
                return state.setAndContinue(ATTACK_ANIM);
            }
            if (this.isFrozen()) {
                return state.setAndContinue(FREEZE_ANIM);
            }
            if (this.getPhase() == PHASE_HUNT && state.isMoving()) {
                return state.setAndContinue(HUNT_ANIM);
            }
            if (state.isMoving()) {
                return state.setAndContinue(WALK_ANIM);
            }
            return state.setAndContinue(IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
