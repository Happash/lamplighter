package com.lamplighter.client.entity;

import com.lamplighter.entity.LamplighterEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class LamplighterRenderer extends GeoEntityRenderer<LamplighterEntity> {
    public LamplighterRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new LamplighterModel());
        this.shadowRadius = 0.65F;
        // Automatically renders lamplighter_glowmask.png in full darkness
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
