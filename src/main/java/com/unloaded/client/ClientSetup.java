package com.unloaded.client;

import com.unloaded.UnloadedMod;
import com.unloaded.entity.E0jarEntity;
import com.unloaded.entity.ModEntities;
import com.unloaded.entity.ZeroEntity;
import net.minecraft.client.renderer.entity.EntityRenderersEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = UnloadedMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ZERO.get(),
                ctx -> new SkinRenderer<ZeroEntity>(ctx, "textures/entity/0x00.png"));
        event.registerEntityRenderer(ModEntities.E0JAR.get(),
                ctx -> new SkinRenderer<E0jarEntity>(ctx, "textures/entity/e0jar.png"));
    }
}
