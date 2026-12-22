package com.lamplighter.entity.goal;

import com.lamplighter.entity.LamplighterEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

public class LamplighterStalkGoal extends Goal {
    private final LamplighterEntity mob;
    private Player target;

    public LamplighterStalkGoal(LamplighterEntity mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (mob.isFrozen() || mob.isStunned() || mob.getPhase() == LamplighterEntity.PHASE_HUNT) {
            return false;
        }
        this.target = mob.level().getNearestPlayer(mob, 28.0D);
        return this.target != null && !this.target.isCreative() && !this.target.isSpectator();
    }

    @Override
    public void tick() {
        if (target == null) return;
        mob.getLookControl().setLookAt(target, 15.0F, 15.0F);
        double dist = mob.distanceTo(target);
        if (dist > 14.0D && !mob.isPlayerLookingAtMe(target)) {
            mob.getNavigation().moveTo(target, 0.85D);
        } else if (dist < 8.0D) {
            mob.getNavigation().stop();
        }
    }
}
