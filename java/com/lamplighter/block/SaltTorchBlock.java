package com.lamplighter.block;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.TorchBlock;

public class SaltTorchBlock extends TorchBlock {
    public SaltTorchBlock(Properties properties) {
        super(properties, ParticleTypes.SOUL_FIRE_FLAME);
    }
}
