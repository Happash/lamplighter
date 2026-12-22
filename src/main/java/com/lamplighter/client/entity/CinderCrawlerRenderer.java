package com.lamplighter.client.entity;

import com.lamplighter.entity.CinderCrawlerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class CinderCrawlerRenderer extends GeoEntityRenderer<CinderCrawlerEntity> {
    public CinderCrawlerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new CinderCrawlerModel());
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
