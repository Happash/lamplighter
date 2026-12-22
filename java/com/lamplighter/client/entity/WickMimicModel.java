package com.lamplighter.client.entity;

import com.lamplighter.LamplighterMod;
import com.lamplighter.entity.WickMimicEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class WickMimicModel extends GeoModel<WickMimicEntity> {
    @Override public ResourceLocation getModelResource(WickMimicEntity e) { return new ResourceLocation(LamplighterMod.MOD_ID, "geo/wick_mimic.geo.json"); }
    @Override public ResourceLocation getTextureResource(WickMimicEntity e) { return new ResourceLocation(LamplighterMod.MOD_ID, "textures/entity/wick_mimic.png"); }
    @Override public ResourceLocation getAnimationResource(WickMimicEntity e) { return new ResourceLocation(LamplighterMod.MOD_ID, "animations/wick_mimic.animation.json"); }
}
