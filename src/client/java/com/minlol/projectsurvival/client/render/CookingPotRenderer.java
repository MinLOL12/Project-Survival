package com.minlol.projectsurvival.client.render;

import com.minlol.projectsurvival.ProjectSurvival;
import com.minlol.projectsurvival.block.CookingPotBlockEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class CookingPotRenderer extends GeoBlockRenderer<CookingPotBlockEntity> {
    public CookingPotRenderer(net.minecraft.client.render.block.entity.BlockEntityRendererFactory.Context context) { super(new Model()); }
    private static class Model extends GeoModel<CookingPotBlockEntity> {
        @Override public Identifier getModelResource(CookingPotBlockEntity animatable) { return ProjectSurvival.id("geo/cooking_pot.geo.json"); }
        @Override public Identifier getTextureResource(CookingPotBlockEntity animatable) { return ProjectSurvival.id("textures/block/cooking_pot.png"); }
        @Override public Identifier getAnimationResource(CookingPotBlockEntity animatable) { return ProjectSurvival.id("animations/cooking_pot.animation.json"); }
    }
}
