package com.lamplighter.client.entity;

import com.lamplighter.LamplighterMod;
import com.lamplighter.entity.LamplighterEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class LamplighterModel extends GeoModel<LamplighterEntity> {
    @Override
    public ResourceLocation getModelResource(LamplighterEntity entity) {
        return new ResourceLocation(LamplighterMod.MOD_ID, "geo/lamplighter.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(LamplighterEntity entity) {
        return new ResourceLocation(LamplighterMod.MOD_ID, "textures/entity/lamplighter.png");
    }

    @Override
    public ResourceLocation getAnimationResource(LamplighterEntity entity) {
        return new ResourceLocation(LamplighterMod.MOD_ID, "animations/lamplighter.animation.json");
    }
}
