package com.hookahmod.client;

import com.mojang.math.Quaternion;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.nio.FloatBuffer;

/** Translate at the rendering boundary so arm IK and hose physics share the same coordinates. */
final class LegacyTransforms {
    private static final ThreadLocal<FloatBuffer> BUFFER = ThreadLocal.withInitial(() -> FloatBuffer.allocate(16));

    private LegacyTransforms() {}

    static Matrix4f matrix(com.mojang.math.Matrix4f source) {
        FloatBuffer buffer = BUFFER.get();
        buffer.clear();
        source.store(buffer);
        // JOML 1.10.5 treats the FloatBuffer constructor as a direct memory read.
        return new Matrix4f().set(buffer.array());
    }

    static Vector3f vector(Vec3 point) {
        return new Vector3f((float) point.x, (float) point.y, (float) point.z);
    }

    static Vec3 point(Vector3f vector) {
        return new Vec3(vector.x, vector.y, vector.z);
    }

    static Quaternion rotation(Quaternionf q) {
        return new Quaternion(q.x, q.y, q.z, q.w);
    }

    static Quaternionf rotation(Quaternion q) {
        return new Quaternionf(q.i(), q.j(), q.k(), q.r());
    }
}
