package com.lamplighter.event;

import com.lamplighter.LamplighterMod;
import com.lamplighter.entity.LamplighterEntity;
import com.lamplighter.registry.ModEntities;
import com.lamplighter.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = LamplighterMod.MOD_ID)
public class JumpscareEventHandler {
    private static final Map<UUID, Float> LAST_YAW = new HashMap<>();
    private static final Map<UUID, Integer> COOLDOWN = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.isCreative() || player.isSpectator()) return;

        UUID id = player.getUUID();
        int cd = COOLDOWN.getOrDefault(id, 2400);
        if (cd > 0) {
            COOLDOWN.put(id, cd - 1);
            LAST_YAW.put(id, player.getYRot());
            return;
        }

        float prevYaw = LAST_YAW.getOrDefault(id, player.getYRot());
        float yawDelta = Math.abs(player.getYRot() - prevYaw);
        LAST_YAW.put(id, player.getYRot());

        ServerLevel level = player.serverLevel();
        int light = level.getMaxLocalRawBrightness(player.blockPosition());

        // Trigger occasional turn-around jumpscare in dark caves or at night!
        if (light <= 5 && yawDelta > 85.0F && level.random.nextFloat() < 0.25F) {
            Vec3 front = player.getLookAngle().normalize().scale(3.6D);
            double sx = player.getX() + front.x;
            double sy = player.getY();
            double sz = player.getZ() + front.z;

            LamplighterEntity ghost = ModEntities.LAMPLIGHTER.get().create(level);
            if (ghost != null) {
                ghost.moveTo(sx, sy, sz, player.getYRot() + 180.0F, 0.0F);
                ghost.setFrozen(true);
                level.addFreshEntity(ghost);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, sx, sy + 1.5D, sz, 18, 0.5D, 1.0D, 0.5D, 0.03D);
            }

            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 45, 0, false, false));
            level.playSound(null, player.blockPosition(), ModSounds.ENTITY_WAIL.get(), SoundSource.HOSTILE, 2.5F, 0.55F);
            COOLDOWN.put(id, 4800 + level.random.nextInt(3600)); // ~4-7 min cooldown
        }
    }
}
