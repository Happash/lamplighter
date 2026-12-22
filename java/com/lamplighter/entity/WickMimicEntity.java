package com.lamplighter.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class WickMimicEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<Boolean> DATA_AWAKENED =
            SynchedEntityData.defineId(WickMimicEntity.class, EntityDataSerializers.BOOLEAN);
    private static final RawAnimation DISGUISE = RawAnimation.begin().thenLoop("animation.wick_mimic.disguise");
    private static final RawAnimation SPLIT_WALK = RawAnimation.begin().thenLoop("animation.wick_mimic.split_walk");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public WickMimicEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 18;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_AWAKENED, false);
    }

    public boolean isAwakened() { return this.entityData.get(DATA_AWAKENED); }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.35D, false));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            Player nearest = this.level().getNearestPlayer(this, 8.5D);
            if (!isAwakened() && nearest != null && !nearest.isCreative() && !nearest.isSpectator()) {
                this.entityData.set(DATA_AWAKENED, true);
                this.playSound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 1.4F, 0.5F);
            }
            if (!isAwakened()) {
                this.getNavigation().stop();
                this.setTarget(null);
            }
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        c.add(new AnimationController<>(this, "controller", 3, s -> s.setAndContinue(isAwakened() ? SPLIT_WALK : DISGUISE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return this.cache; }
}
