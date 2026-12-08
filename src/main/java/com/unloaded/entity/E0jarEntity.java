package com.unloaded.entity;

import com.unloaded.Config;
import com.unloaded.client.ClientHooks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.EnumSet;
import java.util.UUID;

/**
 * e0jar - stands far away watching the player. Once EncounterManager decides the player has
 * noticed it, it starts running at them (with a looping sound on the client).
 * Removal (when it gets close, or on timeout) is handled by EncounterManager.
 */
public class E0jarEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> CHASING =
            SynchedEntityData.defineId(E0jarEntity.class, EntityDataSerializers.BOOLEAN);

    private UUID targetId;

    public E0jarEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setSilent(true);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 192.0); // long path search: it starts very far away
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CHASING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ChaseGoal(this));
    }

    // ---- state ----

    public boolean isChasing() {
        return this.entityData.get(CHASING);
    }

    /** Stand and stare at this player until the chase starts. */
    public void watch(ServerPlayer player) {
        this.targetId = player.getUUID();
    }

    public void startChase(ServerPlayer player) {
        this.targetId = player.getUUID();
        this.entityData.set(CHASING, true);
        this.setAggressive(true);
    }

    private Player getChaseTarget() {
        return this.targetId == null ? null : this.level().getPlayerByUUID(this.targetId);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (CHASING.equals(key) && this.level().isClientSide && this.isChasing()) {
            ClientHooks.startChaseSound(this);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!this.isChasing()) {
            Player target = this.getChaseTarget();
            if (target != null) {
                this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
        }
    }

    // ---- inert / invisible-to-the-player properties (same as 0x00) ----

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean isCustomNameVisible() {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        // not persisted
    }

    // ---- goal ----

    private static class ChaseGoal extends Goal {
        private final E0jarEntity mob;
        private int recalc;

        ChaseGoal(E0jarEntity mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return mob.isChasing() && mob.getChaseTarget() != null;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            recalc = 0;
        }

        @Override
        public void tick() {
            Player target = mob.getChaseTarget();
            if (target == null) return;

            mob.getLookControl().setLookAt(target, 40.0F, 40.0F);

            if (--recalc <= 0) {
                recalc = 10;
                double speed = Config.E0JAR_SPEED.get();
                boolean pathFound = mob.getNavigation().moveTo(target, speed);
                if (!pathFound) {
                    // no path (too far / blocked): just push straight towards the player
                    mob.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), speed);
                }
            }
        }

        @Override
        public void stop() {
            mob.getNavigation().stop();
        }
    }
}
