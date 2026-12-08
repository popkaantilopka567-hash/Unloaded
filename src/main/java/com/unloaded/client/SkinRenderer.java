package com.unloaded.client;

import com.unloaded.UnloadedMod;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Player-shaped renderer with a custom skin and, always, no nametag. */
public class SkinRenderer<T extends Mob> extends HumanoidMobRenderer<T, HumanoidModel<T>> {
    private final ResourceLocation texture;

    public SkinRenderer(EntityRendererProvider.Context context, String texturePath) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.0F);
        this.texture = ResourceLocation.fromNamespaceAndPath(UnloadedMod.MOD_ID, texturePath);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }

    @Override
    protected boolean shouldShowName(T entity) {
        return false;
    }
}
