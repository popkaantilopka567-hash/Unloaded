package com.unloaded.client;

import com.unloaded.entity.E0jarEntity;
import net.minecraft.client.Minecraft;

/** Client-only helpers; only ever called when level().isClientSide. */
public class ClientHooks {
    public static void startChaseSound(E0jarEntity entity) {
        Minecraft.getInstance().getSoundManager().play(new E0jarSoundInstance(entity));
    }
}
