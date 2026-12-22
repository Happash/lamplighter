package com.lamplighter.client.entity;

import com.lamplighter.entity.WickMimicEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class WickMimicRenderer extends GeoEntityRenderer<WickMimicEntity> {
    public WickMimicRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new WickMimicModel());
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
