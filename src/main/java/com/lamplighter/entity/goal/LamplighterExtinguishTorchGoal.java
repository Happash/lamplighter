package com.lamplighter.entity.goal;

import com.lamplighter.Config;
import com.lamplighter.entity.LamplighterEntity;
import com.lamplighter.registry.ModBlocks;
import com.lamplighter.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;

import java.util.EnumSet;

public class LamplighterExtinguishTorchGoal extends Goal {
    private final LamplighterEntity mob;
    private BlockPos torchPos;
    private int cooldown = 0;

    public LamplighterExtinguishTorchGoal(LamplighterEntity mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!Config.ALLOW_EXTINGUISH_TORCHES.get() || mob.isFrozen() || mob.isStunned()) {
            return false;
        }
        if (cooldown > 0) {
            cooldown--;
            return false;
        }
        int r = Config.EXTINGUISH_RADIUS.get();
        BlockPos origin = mob.blockPosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -r; dx <= r; dx += 2) {
            for (int dy = -2; dy <= 3; dy++) {
                for (int dz = -r; dz <= r; dz += 2) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (mob.level().getBlockState(cursor).is(Blocks.TORCH)) {
                        this.torchPos = cursor.immutable();
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void tick() {
        if (torchPos == null) return;
        mob.getNavigation().moveTo(torchPos.getX() + 0.5D, torchPos.getY(), torchPos.getZ() + 0.5D, 0.95D);
        if (mob.blockPosition().closerThan(torchPos, 2.5D)) {
            mob.level().setBlock(torchPos, ModBlocks.EXTINGUISHED_TORCH.get().defaultBlockState(), 3);
            mob.level().playSound(null, torchPos, ModSounds.TORCH_SNUFF.get(), SoundSource.HOSTILE, 1.0F, 0.9F);
            mob.addStolenLight();

            // Occasionally leave a False Lantern lure behind
            if (Config.ALLOW_FALSE_LANTERNS.get() && mob.getRandom().nextFloat() < 0.25F) {
                BlockPos lurePos = torchPos.offset(mob.getRandom().nextInt(3) - 1, 0, mob.getRandom().nextInt(3) - 1);
                if (mob.level().isEmptyBlock(lurePos) && !mob.level().isEmptyBlock(lurePos.below())) {
                    mob.level().setBlock(lurePos, ModBlocks.FALSE_LANTERN.get().defaultBlockState(), 3);
                }
            }

            torchPos = null;
            cooldown = 160;
        }
    }
}
