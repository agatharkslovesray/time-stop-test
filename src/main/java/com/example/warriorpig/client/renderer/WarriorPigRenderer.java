package com.example.warriorpig.client.renderer;

import com.example.warriorpig.client.model.WarriorPigModel;
import com.example.warriorpig.entity.WarriorPigEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class WarriorPigRenderer extends MobRenderer<WarriorPigEntity, WarriorPigModel> {
    private static final ResourceLocation PIG_TEXTURE =
            new ResourceLocation("minecraft", "textures/entity/pig/pig.png");

    public WarriorPigRenderer(EntityRendererProvider.Context context) {
        super(context, new WarriorPigModel(context.bakeLayer(WarriorPigModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(WarriorPigEntity entity) {
        return PIG_TEXTURE;
    }
}
