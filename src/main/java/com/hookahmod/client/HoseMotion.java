package com.hookahmod.client;

import com.hookahmod.HookahMod;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** One damped spring per visible connection, stepped at game ticks and interpolated for drawing. */
final class HoseMotion {
    private static final double MAX_LAG = 0.38;
    private final Map<Object, Spring> connections = new WeakHashMap<>();

    Vec3 offset(Object source, UUID holder, long tick, float partialTick, Vec3 targetAtTick) {
        Spring spring = connections.get(source);
        if (spring == null || !holder.equals(spring.holder)) {
            spring = new Spring(holder, tick, targetAtTick);
            connections.put(source, spring);
            HookahMod.LOGGER.debug("Attached hose spring source={} holder={} tick={} target={}",
                    source, holder, tick, targetAtTick);
        }
        long elapsed = tick - spring.tick;
        if (elapsed < 0 || elapsed > 5 || spring.target.distanceToSqr(targetAtTick) > 9.0) {
            HookahMod.LOGGER.debug("Reset hose after time or position jump holder={} ticks={} from={} to={}",
                    holder, elapsed, spring.target, targetAtTick);
            spring = new Spring(holder, tick, targetAtTick);
            connections.put(source, spring);
        } else if (elapsed > 0) {
            Vec3 delta = targetAtTick.subtract(spring.target).scale(1.0 / elapsed);
            for (int step = 0; step < elapsed; step++) {
                spring.previous = spring.offset;
                Vec3 displaced = spring.offset.subtract(delta);
                spring.velocity = spring.velocity.scale(0.63).subtract(displaced.scale(0.23));
                spring.offset = limit(displaced.add(spring.velocity));
            }
            spring.target = targetAtTick;
            spring.tick = tick;
        }
        return spring.previous.lerp(spring.offset, Mth.clamp(partialTick, 0.0F, 1.0F));
    }

    void release(Object source) {
        Spring removed = connections.remove(source);
        if (removed != null) {
            HookahMod.LOGGER.debug("Released hose spring source={} holder={} lastTick={}",
                    source, removed.holder, removed.tick);
        }
    }

    private static Vec3 limit(Vec3 value) {
        double length = value.length();
        return length > MAX_LAG ? value.scale(MAX_LAG / length) : value;
    }

    private static final class Spring {
        final UUID holder;
        long tick;
        Vec3 target;
        Vec3 previous = Vec3.ZERO;
        Vec3 offset = Vec3.ZERO;
        Vec3 velocity = Vec3.ZERO;

        Spring(UUID holder, long tick, Vec3 target) {
            this.holder = holder;
            this.tick = tick;
            this.target = target;
        }
    }
}
