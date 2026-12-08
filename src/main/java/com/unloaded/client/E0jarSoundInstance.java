package com.unloaded.client;

import com.unloaded.entity.E0jarEntity;
import com.unloaded.sound.ModSounds;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;

/** Looping sound that follows e0jar and stops when it is gone. Louder as it gets closer. */
public class E0jarSoundInstance extends AbstractTickableSoundInstance {
    private final E0jarEntity entity;

    public E0jarSoundInstance(E0jarEntity entity) {
        super(ModSounds.E0JAR_CHASE.get(), SoundSource.HOSTILE, SoundInstance.createUnseededRandom());
        this.entity = entity;
        this.looping = true;
        this.delay = 0;
        this.volume = 1.0F;
        this.x = entity.getX();
        this.y = entity.getY();
        this.z = entity.getZ();
    }

    @Override
    public void tick() {
        if (entity.isRemoved() || !entity.isAlive()) {
            this.stop();
            return;
        }
        this.x = entity.getX();
        this.y = entity.getY();
        this.z = entity.getZ();
    }
}
