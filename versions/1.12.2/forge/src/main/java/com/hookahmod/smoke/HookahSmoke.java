package com.hookahmod.smoke;

import com.hookahmod.config.HookahConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.EnumFacing;
import com.hookahmod.registry.SmokeColor;
import net.minecraft.util.EnumParticleTypes;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.MathHelper;
import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.state.IBlockState;

import javax.annotation.Nullable;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class HookahSmoke {

    private static final int OPEN_LINGER_TICKS = 45;
    private static final int MAX_ROOM_DISTANCE = 64;
    private static final EnumFacing[] DIRECTIONS = EnumFacing.values();
    private static final int ROOM_MIN_PUFFS = 5;
    private static final int ROOM_RECHECK_TICKS = 120;
    private static final int PROBE_PRUNE_INTERVAL = 100;
    private static final int PROBE_CELL_BITS = 2;
    private static final float ROOM_MAX_DENSITY = 14.0f;

    private static final List<LingeringSmoke> LINGERING_SMOKE = new ArrayList<>();
    private static final Map<RoomKey, RoomSmoke> ROOM_SMOKE = new HashMap<>();
    private static final Map<ProbeKey, Integer> FAILED_PROBES = new HashMap<>();
    private static int roomPhaseCounter = 0;

    private static int roomLingerTicks() {
        return HookahConfig.roomLingerSeconds * 20;
    }

    private HookahSmoke() {}

    public static float chargeStrength(float charge) {
        float clamped = MathHelper.clamp(charge, 0.0f, 1.0f);
        return clamped * (0.25f + clamped * 0.75f);
    }

    public static int clientMouthPuffs(float charge) {
        return 6 + (int) (chargeStrength(charge) * 30.0f);
    }

    public static float clientMouthSpeed(float charge) {
        return 0.018f + chargeStrength(charge) * 0.045f;
    }

    public static void spawnExhaleSmoke(WorldServer level, net.minecraft.util.math.Vec3d hookahPoint, EntityPlayerMP player, float charge) {
        spawnExhaleSmoke(level, hookahPoint, player, charge, null);
    }

    public static void spawnExhaleSmoke(WorldServer level, net.minecraft.util.math.Vec3d hookahPoint, EntityPlayerMP player, float charge, @Nullable Vector3f color) {
        float strength = chargeStrength(charge);

        int hookahPuffs = 3 + (int) (strength * 10.0f);
        sendSmoke(level, hookahPoint.x, hookahPoint.y, hookahPoint.z,
                0.12f, 0.05f, 0.12f, 0.018f, hookahPuffs, color);

        net.minecraft.util.math.Vec3d look = player.getLookVec();
        net.minecraft.util.math.Vec3d mouthPoint = new net.minecraft.util.math.Vec3d(
                player.posX + look.x * 0.5,
                player.posY + player.getEyeHeight() - 0.08,
                player.posZ + look.z * 0.5
        );

        int mouthPuffs = 8 + (int) (strength * 44.0f);
        float spread = 0.10f + strength * 0.30f;
        float speed = 0.018f + strength * 0.055f;
        sendSmoke(level, mouthPoint.x, mouthPoint.y, mouthPoint.z,
                spread, 0.07f, spread, speed, mouthPuffs, color, player);

        LINGERING_SMOKE.add(new LingeringSmoke(level.provider.getDimensionType(), mouthPoint, look, strength, OPEN_LINGER_TICKS, color));
        accumulateRoomSmoke(level, new BlockPos(mouthPoint.x, mouthPoint.y, mouthPoint.z), strength, color);
    }

    public static void serverTick(MinecraftServer server) {
        tickLingeringSmoke(server);
        if (!HookahConfig.roomSmokeEnabled) {
            ROOM_SMOKE.clear();
            FAILED_PROBES.clear();
            return;
        }
        tickRoomSmoke(server);
        if (server.getTickCounter() % PROBE_PRUNE_INTERVAL == 0) pruneFailedProbes(server.getTickCounter());
    }

    public static void clear() {
        LINGERING_SMOKE.clear();
        ROOM_SMOKE.clear();
        FAILED_PROBES.clear();
        roomPhaseCounter = 0;
    }

    private static void pruneFailedProbes(int tickCount) {
        if (FAILED_PROBES.isEmpty()) return;
        FAILED_PROBES.values().removeIf(expiry -> expiry <= tickCount);
    }

    private static void tickLingeringSmoke(MinecraftServer server) {
        Iterator<LingeringSmoke> iterator = LINGERING_SMOKE.iterator();
        while (iterator.hasNext()) {
            LingeringSmoke smoke = iterator.next();
            WorldServer level = server.getWorld(smoke.dimension.getId());
            if (level == null || !isChunkLoaded(level, new BlockPos(smoke.position)) || smoke.remainingTicks-- <= 0) {
                iterator.remove();
                continue;
            }

            smoke.position = smoke.position.add(smoke.direction.scale(0.035)).add(0.0, 0.012, 0.0);
            if (smoke.remainingTicks % 4 == 0) {
                int count = 1 + (int) (smoke.strength * 4.0f);
                float spread = 0.10f + smoke.strength * 0.14f;
                sendSmoke(level, smoke.position.x, smoke.position.y, smoke.position.z,
                        spread, 0.05f, spread, 0.006f + smoke.strength * 0.012f, count, smoke.color);
            }
        }
    }

    private static void accumulateRoomSmoke(WorldServer level, BlockPos origin, float strength, @Nullable Vector3f color) {
        if (!HookahConfig.roomSmokeEnabled || !isChunkLoaded(level, origin)) return;
        // Fast path: the puff happened inside a room we are already tracking, so
        // reuse it instead of running another flood fill. The periodic recheck in
        // tickRoomSmoke still re-validates the room, so staleness stays bounded.
        RoomSmoke active = findActiveRoomContaining(level.provider.getDimensionType(), origin);
        if (active != null) {
            applyPuffToRoom(level, active, strength, color);
            return;
        }
        if (ROOM_SMOKE.size() >= HookahConfig.maxRoomClouds) return;

        // Slow path: discover the enclosing room with a one-off flood fill.
        int tickCount = level.getMinecraftServer().getTickCounter();
        ProbeKey probeKey = ProbeKey.of(level.provider.getDimensionType(), origin);
        Integer retryAt = FAILED_PROBES.get(probeKey);
        if (retryAt != null && tickCount < retryAt) return;

        RoomProbe probe = findEnclosedRoom(level, origin);
        if (probe == null) {
            if (HookahConfig.roomProbeCooldownTicks > 0) {
                FAILED_PROBES.put(probeKey, tickCount + HookahConfig.roomProbeCooldownTicks);
            }
            return;
        }
        FAILED_PROBES.remove(probeKey);

        RoomSmoke smoke = ROOM_SMOKE.computeIfAbsent(probe.key, key -> new RoomSmoke(key, probe.airBlocks, probe.airLookup));
        smoke.airBlocks = probe.airBlocks;
        smoke.airLookup = probe.airLookup;
        smoke.origin = probe.start;
        applyPuffToRoom(level, smoke, strength, color);
    }

    private static RoomSmoke findActiveRoomContaining(net.minecraft.world.DimensionType dimension, BlockPos pos) {
        for (RoomSmoke smoke : ROOM_SMOKE.values()) {
            RoomKey k = smoke.key;
            if (!k.dimension.equals(dimension)) continue;
            if (pos.getX() < k.min.getX() || pos.getX() > k.max.getX()
                    || pos.getY() < k.min.getY() || pos.getY() > k.max.getY()
                    || pos.getZ() < k.min.getZ() || pos.getZ() > k.max.getZ()) {
                continue;
            }
            if (smoke.airLookup.contains(pos)) return smoke;
        }
        return null;
    }

    private static void applyPuffToRoom(WorldServer level, RoomSmoke smoke, float strength, @Nullable Vector3f color) {
        smoke.puffs = Math.min(ROOM_MIN_PUFFS, smoke.puffs + 1);
        smoke.remainingTicks = roomLingerTicks();
        smoke.color = copyColor(color);
        if (smoke.puffs < ROOM_MIN_PUFFS) return;

        smoke.density = Math.min(ROOM_MAX_DENSITY, smoke.density + 0.55f + strength * 1.45f);
        smoke.ticks = 0;
        spawnRoomSmoke(level, smoke, true);
    }

    private static void tickRoomSmoke(MinecraftServer server) {
        Iterator<Map.Entry<RoomKey, RoomSmoke>> iterator = ROOM_SMOKE.entrySet().iterator();
        while (iterator.hasNext()) {
            RoomSmoke smoke = iterator.next().getValue();
            WorldServer level = server.getWorld(smoke.key.dimension.getId());
            if (level == null || !isChunkLoaded(level, smoke.origin)) {
                iterator.remove();
                continue;
            }

            smoke.ticks++;
            smoke.age++;
            smoke.remainingTicks--;
            if (smoke.remainingTicks <= 0 || smoke.airBlocks.isEmpty()) {
                iterator.remove();
                continue;
            }

            // Re-validate on a fixed cadence regardless of how often the room is
            // puffed into, staggered per-room (via phase) so the flood fills
            // spread across ticks instead of all landing on the same one.
            if ((smoke.age + smoke.phase) % ROOM_RECHECK_TICKS == 0 && !isStillSameClosedRoom(level, smoke)) {
                iterator.remove();
                continue;
            }

            if (smoke.puffs >= ROOM_MIN_PUFFS && smoke.ticks % 5 == 0 && hasNearbyPlayer(level, smoke.origin)) {
                spawnRoomSmoke(level, smoke, false);
            }
        }
    }

    private static boolean isStillSameClosedRoom(WorldServer level, RoomSmoke smoke) {
        RoomProbe probe = findEnclosedRoom(level, smoke.origin);
        if (probe == null || !probe.key.equals(smoke.key)) return false;

        smoke.airBlocks = probe.airBlocks;
        smoke.airLookup = probe.airLookup;
        smoke.origin = probe.start;
        return true;
    }

    private static void spawnRoomSmoke(WorldServer level, RoomSmoke smoke, boolean immediate) {
        Random random = level.rand;
        int bursts = MathHelper.clamp(1 + (int) (smoke.density * (immediate ? 1.0f : 1.35f)), 1, 18);
        float spread = 0.18f + Math.min(smoke.density, 8.0f) * 0.015f;

        for (int i = 0; i < bursts; i++) {
            BlockPos pos = smoke.airBlocks.get(random.nextInt(smoke.airBlocks.size()));
            if (!canSmokeOccupy(level, pos)) continue;

            double x = pos.getX() + 0.18 + random.nextDouble() * 0.64;
            double y = pos.getY() + 0.15 + random.nextDouble() * 0.70;
            double z = pos.getZ() + 0.18 + random.nextDouble() * 0.64;
            sendSmoke(level, x, y, z, spread, 0.08f, spread, 0.004f, 1, smoke.color);
        }
    }

    private static RoomProbe findEnclosedRoom(WorldServer level, BlockPos origin) {
        if (level.isOutsideBuildHeight(origin) || !isChunkLoaded(level, origin)) return null;
        BlockPos start = findSmokeStart(level, origin);
        if (start == null) return null;
        if (hasVerticalLeak(level, start)) return null;

        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        List<BlockPos> airBlocks = new ArrayList<>();
        BlockPos min = start;
        BlockPos max = start;
        BlockPos anchor = start;

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            BlockPos current = queue.removeFirst();
            airBlocks.add(current);
            if (current.toLong() < anchor.toLong()) anchor = current;

            min = new BlockPos(
                    Math.min(min.getX(), current.getX()),
                    Math.min(min.getY(), current.getY()),
                    Math.min(min.getZ(), current.getZ()));
            max = new BlockPos(
                    Math.max(max.getX(), current.getX()),
                    Math.max(max.getY(), current.getY()),
                    Math.max(max.getZ(), current.getZ()));

            if (airBlocks.size() > HookahConfig.maxRoomAirBlocks) return null;

            for (EnumFacing direction : DIRECTIONS) {
                BlockPos next = current.offset(direction);
                if (isOutsideProbeBounds(level, origin, next)) return null;
                if (visited.contains(next) || !canSmokeOccupy(level, next) || !visited.add(next)) continue;
                queue.add(next);
            }
        }

        RoomKey key = new RoomKey(level.provider.getDimensionType(), min.toImmutable(), max.toImmutable(), anchor.toImmutable());
        return new RoomProbe(key, airBlocks, visited, start);
    }

    private static BlockPos findSmokeStart(WorldServer level, BlockPos origin) {
        if (canSmokeOccupy(level, origin)) return origin.toImmutable();

        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos candidate = origin.add(dx, dy, dz);
                    if (canSmokeOccupy(level, candidate)) return candidate.toImmutable();
                }
            }
        }
        return null;
    }

    // Open to the sky means the puff escapes upwards and no room forms. The
    // heightmap answers that in constant time instead of walking the column.
    private static boolean hasVerticalLeak(WorldServer level, BlockPos start) {
        var chunk = level.getChunkProvider().getLoadedChunk(start.getX() >> 4, start.getZ() >> 4);
        if (chunk == null) return true;
        int firstFree = chunk.getHeightValue(start.getX() & 15, start.getZ() & 15);
        return firstFree <= start.getY() + 1;
    }

    private static boolean isOutsideProbeBounds(WorldServer level, BlockPos origin, BlockPos pos) {
        return !isChunkLoaded(level, pos)
                || pos.getY() < 0
                || pos.getY() >= level.getHeight()
                || Math.abs(pos.getX() - origin.getX()) > MAX_ROOM_DISTANCE
                || Math.abs(pos.getY() - origin.getY()) > MAX_ROOM_DISTANCE
                || Math.abs(pos.getZ() - origin.getZ()) > MAX_ROOM_DISTANCE;
    }

    private static boolean canSmokeOccupy(WorldServer level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos)) return false;
        var chunk = level.getChunkProvider().getLoadedChunk(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null) return false;
        IBlockState state = chunk.getBlockState(pos);
        if (state.getMaterial().isLiquid()) return false;
        if (state.getBlock().isAir(state, level, pos) || state.getCollisionBoundingBox(level, pos) == null) return true;
        if (state.getBlock() instanceof BlockDoor && state.getValue(BlockDoor.OPEN)) return true;
        if (state.getBlock() instanceof BlockTrapDoor && state.getValue(BlockTrapDoor.OPEN)) return true;
        return state.getBlock() instanceof BlockFenceGate && state.getValue(BlockFenceGate.OPEN);
    }

    private static boolean isChunkLoaded(WorldServer level, BlockPos pos) {
        return level.getChunkProvider().getLoadedChunk(pos.getX() >> 4, pos.getZ() >> 4) != null;
    }

    // Nobody in range means every particle packet would be dropped anyway, so
    // an empty room costs one distance check per burst window instead of a
    // scatter of random block lookups.
    private static boolean hasNearbyPlayer(WorldServer level, BlockPos pos) {
        double rangeSqr = (double) HookahConfig.smokeParticleRange * HookahConfig.smokeParticleRange;
        for (var player : level.playerEntities) {
            if (player.getPositionVector().squareDistanceTo(com.hookahmod.LegacyWorld.center(pos)) <= rangeSqr) return true;
        }
        return false;
    }

    private static void sendSmoke(WorldServer level, double x, double y, double z,
                                  float xSpread, float ySpread, float zSpread, float speed, int count,
                                  @Nullable Vector3f color) {
        sendSmoke(level, x, y, z, xSpread, ySpread, zSpread, speed, count, color, null);
    }

    private static void sendSmoke(WorldServer level, double x, double y, double z,
                                  float xSpread, float ySpread, float zSpread, float speed, int count,
                                  @Nullable Vector3f color, @Nullable EntityPlayerMP except) {
        var particle = color == null ? SmokeColor.PLAIN : SmokeColor.create(color.x(), color.y(), color.z());
        particle.send(level, x, y, z, count, xSpread, ySpread, zSpread, speed, except);
    }

    @Nullable
    private static Vector3f copyColor(@Nullable Vector3f color) {
        return color == null ? null : new Vector3f(color);
    }

    private static final class LingeringSmoke {
        private final net.minecraft.world.DimensionType dimension;
        private final net.minecraft.util.math.Vec3d direction;
        private final float strength;
        @Nullable
        private final Vector3f color;
        private net.minecraft.util.math.Vec3d position;
        private int remainingTicks;

        private LingeringSmoke(net.minecraft.world.DimensionType dimension, net.minecraft.util.math.Vec3d position, net.minecraft.util.math.Vec3d direction,
                               float strength, int remainingTicks, @Nullable Vector3f color) {
            this.dimension = dimension;
            this.position = position;
            this.direction = direction.normalize();
            this.strength = strength;
            this.remainingTicks = remainingTicks;
            this.color = copyColor(color);
        }
    }

    private record RoomKey(net.minecraft.world.DimensionType dimension, BlockPos min, BlockPos max, BlockPos anchor) {}

    private record ProbeKey(net.minecraft.world.DimensionType dimension, int cellX, int cellY, int cellZ) {
        private static ProbeKey of(net.minecraft.world.DimensionType dimension, BlockPos pos) {
            return new ProbeKey(dimension,
                    pos.getX() >> PROBE_CELL_BITS,
                    pos.getY() >> PROBE_CELL_BITS,
                    pos.getZ() >> PROBE_CELL_BITS);
        }
    }

    private record RoomProbe(RoomKey key, List<BlockPos> airBlocks, Set<BlockPos> airLookup, BlockPos start) {}

    private static final class RoomSmoke {
        private final RoomKey key;
        private final int phase;
        private BlockPos origin;
        private List<BlockPos> airBlocks;
        private Set<BlockPos> airLookup;
        private float density;
        @Nullable
        private Vector3f color;
        private int puffs;
        private int remainingTicks = roomLingerTicks();
        private int ticks;
        private int age;

        private RoomSmoke(RoomKey key, List<BlockPos> airBlocks, Set<BlockPos> airLookup) {
            this.key = key;
            this.airBlocks = airBlocks;
            this.airLookup = airLookup;
            this.origin = key.min;
            this.phase = roomPhaseCounter;
            roomPhaseCounter = (roomPhaseCounter + 1) % ROOM_RECHECK_TICKS;
        }
    }
}
