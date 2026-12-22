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
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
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
    private static final EntityDataAccessor<Integer> DATA_SQUEEZE =
            SynchedEntityData.defineId(LamplighterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_DYING =
            SynchedEntityData.defineId(LamplighterEntity.class, EntityDataSerializers.BOOLEAN);

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.lamplighter.idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("animation.lamplighter.walk");
    private static final RawAnimation FREEZE_ANIM = RawAnimation.begin().thenLoop("animation.lamplighter.freeze");
    private static final RawAnimation HUNT_ANIM = RawAnimation.begin().thenLoop("animation.lamplighter.hunt");
    private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("animation.lamplighter.attack");
    private static final RawAnimation CROUCH_2_ANIM = RawAnimation.begin().thenLoop("animation.lamplighter.crouch_2");
    private static final RawAnimation CRAWL_1_ANIM = RawAnimation.begin().thenLoop("animation.lamplighter.crawl_1");
    private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("animation.lamplighter.death");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int stunTicks = 0;
    private int huntCooldown = 0;
    private int roarTimer = 260;
    private int wailTimer = 460;
    private int distantWatchTicks = 0;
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
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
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
        this.entityData.define(DATA_SQUEEZE, 0);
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
    public int getSqueezeState() { return this.entityData.get(DATA_SQUEEZE); }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        int sq = this.entityData.get(DATA_SQUEEZE);
        if (sq == 2) return EntityDimensions.scalable(0.8F, 0.85F); // Fits 1-block gap!
        if (sq == 1) return EntityDimensions.scalable(0.85F, 1.85F); // Fits 2-block tunnel!
        return super.getDimensions(pose);
    }

    private void updateSqueezeState() {
        BlockPos pos = this.blockPosition();
        boolean blockAt1 = !this.level().getBlockState(pos.above(1)).getCollisionShape(this.level(), pos.above(1)).isEmpty();
        boolean blockAt2 = !this.level().getBlockState(pos.above(2)).getCollisionShape(this.level(), pos.above(2)).isEmpty();
        boolean blockAt3 = !this.level().getBlockState(pos.above(3)).getCollisionShape(this.level(), pos.above(3)).isEmpty();
        int desired = blockAt1 ? 2 : ((blockAt2 || blockAt3) ? 1 : 0);
        if (desired != this.entityData.get(DATA_SQUEEZE)) {
            this.entityData.set(DATA_SQUEEZE, desired);
            this.refreshDimensions();
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (this.isFrozen()) return false;
        this.entityData.set(DATA_ATTACK_TICKS, 14);
        this.playSound(SoundEvents.ANVIL_LAND, 0.75F, 0.58F);
        // Ward charm reduces incoming damage if player holds/carries one
        if (target instanceof Player player && player.getInventory().contains(new ItemStack(ModItems.WARD_CHARM.get()))) {
            return target.hurt(this.damageSources().mobAttack(this), (float)(this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.7D));
        }
        return super.doHurtTarget(target);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!this.level().isClientSide) {
            this.entityData.set(DATA_DYING, true);
            this.getNavigation().stop();
            this.level().playSound(null, this.blockPosition(), ModSounds.ENTITY_HUNT.get(), SoundSource.HOSTILE, 2.0F, 0.5F);
        }
    }

    @Override
    protected void tickDeath() {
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

            if (this.customDeathTicks >= 48 && !this.pickaxeDropped) {
                this.pickaxeDropped = true;
                // Launch his massive pickaxe UP out of the ground where he was pulled under
                ItemEntity pick = new ItemEntity(serverLevel, this.getX(), this.getY() + 0.35D, this.getZ(),
                        new ItemStack(ModItems.RUSTED_PICKAXE.get()));
                pick.setDeltaMovement((this.random.nextDouble() - 0.5D) * 0.16D, 0.54D, (this.random.nextDouble() - 0.5D) * 0.16D);
                serverLevel.addFreshEntity(pick);

                // Drop 1-2 Soot Shards
                ItemEntity shard = new ItemEntity(serverLevel, this.getX(), this.getY() + 0.3D, this.getZ(),
                        new ItemStack(ModItems.SOOT_SHARD.get(), 1 + this.random.nextInt(2)));
                shard.setDeltaMovement((this.random.nextDouble() - 0.5D) * 0.2D, 0.42D, (this.random.nextDouble() - 0.5D) * 0.2D);
                serverLevel.addFreshEntity(shard);

                serverLevel.playSound(null, this.blockPosition(), SoundEvents.ANVIL_FALL, SoundSource.HOSTILE, 1.3F, 0.8F);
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
        // Slightly generous FOV cone so looking in his direction immediately freezes him
        return dot > Math.max(0.55D, 1.0D - 0.16D / Math.max(dist * 0.10D, 0.45D)) && player.hasLineOfSight(this);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isCustomDying()) return;

        if (!this.level().isClientSide) {
            int atk = this.entityData.get(DATA_ATTACK_TICKS);
            if (atk > 0) this.entityData.set(DATA_ATTACK_TICKS, atk - 1);

            updateSqueezeState();
            if (this.stunTicks > 0) {
                this.stunTicks--;
                this.getNavigation().stop();
                return;
            }
            if (this.huntCooldown > 0) this.huntCooldown--;

            Player nearest = this.level().getNearestPlayer(this, 32.0D);
            if (nearest != null && !nearest.isCreative() && !nearest.isSpectator()) {
                boolean lookedAt = isPlayerLookingAtMe(nearest);

                // CORE MECHANIC: Freeze completely when watched; stalk & ATTACK when NOT watched!
                if (lookedAt) {
                    // Distant watch & vanish: stares briefly from far away, then disappears into smoke!
                    if (this.distanceTo(nearest) >= 18.0D) {
                        this.distantWatchTicks++;
                        if (this.distantWatchTicks > 28 && this.level() instanceof ServerLevel sl) {
                            sl.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.8D, this.getZ(), 28, 0.7D, 1.4D, 0.7D, 0.04D);
                            sl.playSound(null, this.blockPosition(), ModSounds.LANTERN_CLICK.get(), SoundSource.HOSTILE, 1.4F, 0.6F);
                            this.discard();
                            return;
                        }
                    } else {
                        this.distantWatchTicks = 0;
                    }
                    this.setFrozen(true);
                    this.setTarget(null);
                    this.getNavigation().stop();
                } else {
                    this.setFrozen(false);
                    if (!isNearSaltTorch(nearest.blockPosition())) {
                        triggerHunt(nearest);
                    }
                    // Loud terrifying roar roughly every ~15 seconds (260-340 ticks) when player can't see him!
                    this.roarTimer--;
                    // Occasional agonized pained wail sound
                    this.wailTimer--;
                    if (this.wailTimer <= 0) {
                        this.wailTimer = 440 + this.random.nextInt(320);
                        this.level().playSound(null, this.blockPosition(), ModSounds.ENTITY_WAIL.get(),
                                SoundSource.HOSTILE, 2.2F, 0.58F + this.random.nextFloat() * 0.14F);
                    }
                    if (this.roarTimer <= 0) {
                        this.roarTimer = 260 + this.random.nextInt(80);
                        this.level().playSound(null, this.blockPosition(), ModSounds.ENTITY_HUNT.get(),
                                SoundSource.HOSTILE, 2.8F, 0.52F + this.random.nextFloat() * 0.12F);
                    }
                }

                if (this.getPhase() == PHASE_HUNT && !this.isFrozen() && this.distanceTo(nearest) < 12.0D) {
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
        } else if (!this.isFrozen() && this.getDeltaMovement().horizontalDistanceSqr() > 0.0008D && this.random.nextFloat() < 0.6F) {
            // Trailing sparks & stone dust RIGHT behind him where the pickaxe blade & lantern scrape the ground!
            Vec3 back = this.getLookAngle().scale(-1.0D).normalize();
            double tx = this.getX() + back.x * 1.15D + (this.random.nextDouble() - 0.5D) * 0.75D;
            double tz = this.getZ() + back.z * 1.15D + (this.random.nextDouble() - 0.5D) * 0.75D;
            this.level().addParticle(ParticleTypes.SMOKE, tx, this.getY() + 0.06D, tz, 0.0D, 0.015D, 0.0D);
            if (this.random.nextFloat() < 0.25F) {
                this.level().addParticle(ParticleTypes.CRIT, tx, this.getY() + 0.08D, tz, 0.0D, 0.03D, 0.0D);
            }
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
            if (this.isCustomDying()) return state.setAndContinue(DEATH_ANIM);
            if (this.entityData.get(DATA_ATTACK_TICKS) > 0) return state.setAndContinue(ATTACK_ANIM);
            if (this.isFrozen()) return state.setAndContinue(FREEZE_ANIM);
            int sq = this.entityData.get(DATA_SQUEEZE);
            if (sq == 2) return state.setAndContinue(CRAWL_1_ANIM);
            if (sq == 1) return state.setAndContinue(CROUCH_2_ANIM);
            if (this.getPhase() == PHASE_HUNT && state.isMoving()) return state.setAndContinue(HUNT_ANIM);
            if (state.isMoving()) return state.setAndContinue(WALK_ANIM);
            return state.setAndContinue(IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
