package com.unloaded.entity;

import com.unloaded.UnloadedMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, UnloadedMod.MOD_ID);

    /** "unloaded:0x00" - no lang entry, no nametag: the name exists only in the files. */
    public static final DeferredHolder<EntityType<?>, EntityType<ZeroEntity>> ZERO = ENTITY_TYPES.register("0x00",
            () -> EntityType.Builder.of(ZeroEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(16) // chunks; the real limit is the server view distance
                    .updateInterval(20)
                    .noSummon()
                    .build("0x00"));

    /** "unloaded:e0jar" - same rules: never shown by name. */
    public static final DeferredHolder<EntityType<?>, EntityType<E0jarEntity>> E0JAR = ENTITY_TYPES.register("e0jar",
            () -> EntityType.Builder.of(E0jarEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(16)
                    .updateInterval(3)       // frequent updates so the run looks smooth
                    .noSummon()
                    .build("e0jar"));
}
