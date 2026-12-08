package com.unloaded.sound;

import com.unloaded.UnloadedMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, UnloadedMod.MOD_ID);

    /** Played to the player when 0x00 appears. */
    public static final DeferredHolder<SoundEvent, SoundEvent> DEEP_CAVE = register("deep_cave");

    /** Looped by the client while e0jar is chasing (follows the entity). */
    public static final DeferredHolder<SoundEvent, SoundEvent> E0JAR_CHASE = register("e0jar_chase");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(UnloadedMod.MOD_ID, name)));
    }
}
