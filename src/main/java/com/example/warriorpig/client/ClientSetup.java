package com.example.warriorpig.client;

import com.example.warriorpig.WarriorPigMod;
import com.example.warriorpig.client.model.WarriorPigModel;
import com.example.warriorpig.client.renderer.WarriorPigRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WarriorPigMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(WarriorPigMod.WARRIOR_PIG.get(), WarriorPigRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(WarriorPigModel.LAYER_LOCATION, WarriorPigModel::createBodyLayer);
    }
}
