package com.unloaded;

import com.unloaded.entity.E0jarEntity;
import com.unloaded.entity.ModEntities;
import com.unloaded.entity.ZeroEntity;
import com.unloaded.sound.ModSounds;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@Mod(UnloadedMod.MOD_ID)
public class UnloadedMod {
    public static final String MOD_ID = "unloaded";

    public UnloadedMod(IEventBus modBus, ModContainer container) {
        ModEntities.ENTITY_TYPES.register(modBus);
        ModSounds.SOUNDS.register(modBus);

        modBus.addListener(UnloadedMod::onAttributes);
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        NeoForge.EVENT_BUS.register(EncounterManager.class);
    }

    private static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.ZERO.get(), ZeroEntity.createAttributes().build());
        event.put(ModEntities.E0JAR.get(), E0jarEntity.createAttributes().build());
    }
}
