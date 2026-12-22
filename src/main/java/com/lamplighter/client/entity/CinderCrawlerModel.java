package com.lamplighter.client.entity;

import com.lamplighter.LamplighterMod;
import com.lamplighter.entity.CinderCrawlerEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class CinderCrawlerModel extends GeoModel<CinderCrawlerEntity> {
    @Override public ResourceLocation getModelResource(CinderCrawlerEntity e) { return new ResourceLocation(LamplighterMod.MOD_ID, "geo/cinder_crawler.geo.json"); }
    @Override public ResourceLocation getTextureResource(CinderCrawlerEntity e) { return new ResourceLocation(LamplighterMod.MOD_ID, "textures/entity/cinder_crawler.png"); }
    @Override public ResourceLocation getAnimationResource(CinderCrawlerEntity e) { return new ResourceLocation(LamplighterMod.MOD_ID, "animations/cinder_crawler.animation.json"); }
}
