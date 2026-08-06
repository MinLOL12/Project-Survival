package com.minlol.projectsurvival.client.render;

import com.minlol.projectsurvival.ProjectSurvival;
import com.minlol.projectsurvival.block.RealisticCampfireBlockEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class RealisticCampfireRenderer extends GeoBlockRenderer<RealisticCampfireBlockEntity> {
    public RealisticCampfireRenderer(net.minecraft.client.render.block.entity.BlockEntityRendererFactory.Context context) { super(new Model()); }
    private static class Model extends GeoModel<RealisticCampfireBlockEntity> {
        @Override public Identifier getModelResource(RealisticCampfireBlockEntity animatable) { return ProjectSurvival.id("geo/realistic_campfire.geo.json"); }
        @Override public Identifier getTextureResource(RealisticCampfireBlockEntity animatable) { return ProjectSurvival.id("textures/block/realistic_campfire.png"); }
        @Override public Identifier getAnimationResource(RealisticCampfireBlockEntity animatable) { return ProjectSurvival.id("animations/realistic_campfire.animation.json"); }
    }
}
