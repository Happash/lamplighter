package com.lamplighter.client;

import com.lamplighter.LamplighterMod;
import com.lamplighter.entity.LamplighterEntity;
import com.mojang.blaze3d.shaders.FogShape;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = LamplighterMod.MOD_ID, value = Dist.CLIENT)
public class ClientHorrorEffects {
    private static final ResourceKey<Biome> ASH_FOREST =
            ResourceKey.create(Registries.BIOME, new ResourceLocation(LamplighterMod.MOD_ID, "ash_forest"));
    private static final ResourceKey<Biome> COAL_HOLLOW =
            ResourceKey.create(Registries.BIOME, new ResourceLocation(LamplighterMod.MOD_ID, "coal_hollow"));
    private static final ResourceLocation DREAD_SHADER =
            new ResourceLocation(LamplighterMod.MOD_ID, "shaders/post/dread.json");

    private static float dreadLevel = 0.0F;
    private static boolean shaderActive = false;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) {
            dreadLevel = 0.0F;
            return;
        }

        boolean inHorrorBiome = mc.level.getBiome(player.blockPosition()).is(ASH_FOREST)
                || mc.level.getBiome(player.blockPosition()).is(COAL_HOLLOW);

        List<LamplighterEntity> nearby = mc.level.getEntitiesOfClass(
                LamplighterEntity.class, player.getBoundingBox().inflate(28.0D));

        float target = inHorrorBiome ? 0.65F : 0.0F;
        if (!nearby.isEmpty()) {
            double closest = nearby.stream().mapToDouble(player::distanceTo).min().orElse(28.0D);
            float proximity = (float) Math.max(0.0D, Math.min(1.0D, 1.0D - (closest / 28.0D)));
            target = Math.max(target, proximity);
        }

        dreadLevel += (target - dreadLevel) * 0.08F;

        // Toggle built-in desaturate horror shader when dread is high
        if (dreadLevel > 0.35F && !shaderActive) {
            mc.gameRenderer.loadEffect(DREAD_SHADER);
            shaderActive = true;
        } else if (dreadLevel <= 0.25F && shaderActive) {
            mc.gameRenderer.shutdownEffect();
            shaderActive = false;
        }
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (dreadLevel <= 0.05F) return;
        float far = 110.0F - (dreadLevel * 88.0F);
        float near = Math.max(1.5F, 18.0F - (dreadLevel * 16.0F));
        event.setNearPlaneDistance(near);
        event.setFarPlaneDistance(far);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (dreadLevel <= 0.05F) return;
        float t = Math.min(1.0F, dreadLevel);
        // Dark charcoal fog with faint crimson dread tint at close range
        float tr = 0.04F + (t > 0.7F ? 0.08F : 0.0F);
        float tg = 0.03F;
        float tb = 0.04F;
        event.setRed(event.getRed() * (1.0F - t) + tr * t);
        event.setGreen(event.getGreen() * (1.0F - t) + tg * t);
        event.setBlue(event.getBlue() * (1.0F - t) + tb * t);
    }
}
