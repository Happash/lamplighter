package com.lamplighter.entity.goal;

import com.lamplighter.Config;
import com.lamplighter.entity.LamplighterEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

public class LamplighterHuntGoal extends MeleeAttackGoal {
    private final LamplighterEntity lamplighter;

    public LamplighterHuntGoal(LamplighterEntity mob) {
        super(mob, 1.35D, true);
        this.lamplighter = mob;
    }

    @Override
    public boolean canUse() {
        return !lamplighter.isStunned()
                && lamplighter.getPhase() == LamplighterEntity.PHASE_HUNT
                && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = lamplighter.getTarget();
        return !lamplighter.isStunned()
                && target != null
                && !lamplighter.isNearSaltTorch(target.blockPosition())
                && super.canContinueToUse();
    }

    @Override
    public void tick() {
        double speedBoost = 1.35D + lamplighter.getStolenLight() * Config.STOLEN_LIGHT_SPEED_BONUS.get();
        lamplighter.getNavigation().setSpeedModifier(speedBoost);
        super.tick();
    }
}
