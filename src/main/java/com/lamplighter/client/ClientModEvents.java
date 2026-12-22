package com.lamplighter.client;

import com.lamplighter.LamplighterMod;
import com.lamplighter.client.entity.*;
import com.lamplighter.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = LamplighterMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.LAMPLIGHTER.get(), LamplighterRenderer::new);
        event.registerEntityRenderer(ModEntities.CINDER_CRAWLER.get(), CinderCrawlerRenderer::new);
        event.registerEntityRenderer(ModEntities.WICK_MIMIC.get(), WickMimicRenderer::new);
    }
}
