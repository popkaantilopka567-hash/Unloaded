package com.unloaded;

import com.unloaded.entity.E0jarEntity;
import com.unloaded.entity.ModEntities;
import com.unloaded.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Server-side brain of the mod. One encounter per player at a time:
 *
 *  0x00  - appears on the farthest loaded chunk ring, cave sound, gone after 10 s or when approached.
 *  e0jar - appears far away and watches; when the player looks at it, it runs at them
 *          (looping sound on the client) and vanishes when it gets close.
 *
 * Lifetimes/vanishing are decided here rather than in the entities, because entities on the very
 * edge of the view distance may sit in non-ticking chunks and would never tick themselves.
 */
public class EncounterManager {
    private enum Kind {ZERO, E0JAR}

    private static final class Active {
        final Kind kind;
        final UUID entityId;
        final ResourceKey<Level> dimension;
        final int spawnTick;
        int chaseStartTick = -1;

        Active(Kind kind, UUID entityId, ResourceKey<Level> dimension, int spawnTick) {
            this.kind = kind;
            this.entityId = entityId;
            this.dimension = dimension;
            this.spawnTick = spawnTick;
        }
    }

    private static final Random RNG = new Random();
    /** player -> ticks until the next encounter */
    private static final Map<UUID, Integer> COOLDOWN = new HashMap<>();
    /** player -> encounter currently out there */
    private static final Map<UUID, Active> ACTIVE = new HashMap<>();

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        int now = server.getTickCount();

        // 1) manage encounters that are out there
        Iterator<Map.Entry<UUID, Active>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Active> e = it.next();
            Active a = e.getValue();
            ServerPlayer player = server.getPlayerList().getPlayer(e.getKey());
            ServerLevel level = server.getLevel(a.dimension);
            Entity entity = level == null ? null : level.getEntity(a.entityId);

            boolean remove = entity == null || !entity.isAlive()
                    || player == null || !player.isAlive()
                    || player.level() != entity.level();
            if (!remove) {
                remove = a.kind == Kind.ZERO ? updateZero(a, player, entity, now)
                        : updateE0jar(a, player, entity, now);
            }
            if (remove) {
                if (entity != null) entity.discard();
                it.remove();
            }
        }

        // 2) schedule new encounters
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID id = player.getUUID();
            if (ACTIVE.containsKey(id) || player.isSpectator() || !player.isAlive()) continue;
            if (Config.OVERWORLD_ONLY.get() && player.level().dimension() != Level.OVERWORLD) continue;

            int cd = COOLDOWN.computeIfAbsent(id, k -> randomDelay());
            if (cd > 0) {
                COOLDOWN.put(id, cd - 1);
                continue;
            }
            Kind kind = RNG.nextInt(100) < Config.E0JAR_CHANCE.get() ? Kind.E0JAR : Kind.ZERO;
            COOLDOWN.put(id, trySpawn(player, kind, now) ? randomDelay() : 100); // failed: retry in 5 s
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        ACTIVE.clear();
        COOLDOWN.clear();
    }

    // ---------------------------------------------------------------- updates

    /** @return true if the entity should be removed */
    private static boolean updateZero(Active a, ServerPlayer player, Entity entity, int now) {
        if (now - a.spawnTick >= Config.ZERO_LIFETIME_SECONDS.get() * 20) return true;
        return isCloser(player, entity, Config.ZERO_VANISH_DISTANCE.get()); // someone came close
    }

    /** @return true if the entity should be removed */
    private static boolean updateE0jar(Active a, ServerPlayer player, Entity entity, int now) {
        if (!(entity instanceof E0jarEntity e0jar)) return true;

        if (isCloser(player, entity, Config.E0JAR_CATCH_DISTANCE.get())) return true; // ran up close -> gone

        if (!e0jar.isChasing()) {
            if (now - a.spawnTick > Config.E0JAR_WAIT_SECONDS.get() * 20) return true; // never noticed
            if (now % 5 == 0 && playerSees(player, e0jar)) {
                e0jar.startChase(player);
                a.chaseStartTick = now;
            }
            return false;
        }
        return now - a.chaseStartTick > Config.E0JAR_CHASE_TIMEOUT_SECONDS.get() * 20; // gave up
    }

    private static boolean isCloser(ServerPlayer player, Entity entity, double blocks) {
        return player.distanceToSqr(entity) <= blocks * blocks;
    }

    /** The entity is near the centre of the player's view and nothing solid is in between. */
    private static boolean playerSees(ServerPlayer player, Entity entity) {
        Vec3 eye = player.getEyePosition();
        Vec3 head = entity.getEyePosition();
        Vec3 toHead = head.subtract(eye);
        double len = toHead.length();
        if (len < 1.0E-3) return true;

        double cos = Math.cos(Math.toRadians(Config.NOTICE_ANGLE.get()));
        if (player.getViewVector(1.0F).dot(toHead.scale(1.0 / len)) < cos) return false;

        Vec3 body = entity.position().add(0, entity.getBbHeight() * 0.5, 0);
        return clearLine(player, eye, head) || clearLine(player, eye, body);
    }

    private static boolean clearLine(ServerPlayer player, Vec3 from, Vec3 to) {
        // not LivingEntity#hasLineOfSight: it gives up beyond 128 blocks
        return player.level().clip(new ClipContext(from, to,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS;
    }

    // ---------------------------------------------------------------- spawning

    private static int randomDelay() {
        int a = Config.MIN_DELAY_SECONDS.get();
        int b = Config.MAX_DELAY_SECONDS.get();
        int min = Math.min(a, b);
        int max = Math.max(a, b);
        return (min + RNG.nextInt(max - min + 1)) * 20;
    }

    private static boolean trySpawn(ServerPlayer player, Kind kind, int now) {
        ServerLevel level = player.serverLevel();
        MinecraftServer server = level.getServer();
        int view = Math.min(server.getPlayerList().getViewDistance(), player.requestedViewDistance());

        // 0x00: right on the edge of what the client still receives entities from.
        // e0jar: it has to walk, so it must stand in an entity-ticking chunk -> also within simulation distance.
        int chunks = kind == Kind.ZERO
                ? view - 1
                : Math.min(view - 1, server.getPlayerList().getSimulationDistance() - 1);
        if (chunks < 4) return false;
        double distance = chunks * 16.0 - 3.0;

        for (int attempt = 0; attempt < 10; attempt++) {
            double angle = RNG.nextDouble() * Math.PI * 2;
            int x = Mth.floor(player.getX() + Math.cos(angle) * distance);
            int z = Mth.floor(player.getZ() + Math.sin(angle) * distance);

            if (!level.hasChunkAt(new BlockPos(x, level.getMinBuildHeight(), z))) continue;

            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos ground = feet.below();

            if (!level.getFluidState(ground).isEmpty() || !level.getFluidState(feet).isEmpty()) continue;
            if (!level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP)) continue;
            if (!level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()) continue;

            Mob entity;
            if (kind == Kind.ZERO) {
                entity = ModEntities.ZERO.get().create(level);
            } else {
                entity = ModEntities.E0JAR.get().create(level);
            }
            if (entity == null) return false;

            double ex = x + 0.5, ez = z + 0.5;
            float yaw = (float) (Mth.atan2(player.getZ() - ez, player.getX() - ex) * (180.0 / Math.PI)) - 90.0F;
            entity.moveTo(ex, y, ez, yaw, 0.0F);
            entity.setYHeadRot(yaw);
            entity.setYBodyRot(yaw);
            if (entity instanceof E0jarEntity e0jar) e0jar.watch(player);

            if (!level.addFreshEntity(entity)) return false;

            ACTIVE.put(player.getUUID(), new Active(kind, entity.getUUID(), level.dimension(), now));

            if (kind == Kind.ZERO) {
                // sent straight to the player so it is audible however far the entity is
                player.playNotifySound(ModSounds.DEEP_CAVE.get(), SoundSource.AMBIENT, 1.0F, 0.9F);
            }
            return true;
        }
        return false;
    }
}
