package com.hookahmod.client.legacy;

import com.mojang.blaze3d.vertex.BufferBuilder;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class VertexConsumer {
    private final BufferBuilder out;
    private final boolean outline;
    private final Vector3f vector = new Vector3f();

    VertexConsumer(BufferBuilder out, boolean outline) {
        this.out = out;
        this.outline = outline;
    }

    public VertexConsumer vertex(Matrix4f pose, float x, float y, float z) {
        pose.transformPosition(vector.set(x, y, z));
        out.vertex(vector.x, vector.y, vector.z);
        return this;
    }

    public VertexConsumer color(int red, int green, int blue, int alpha) {
        out.color(red, green, blue, alpha);
        return this;
    }

    public VertexConsumer uv(float u, float v) {
        out.uv(u, v);
        return this;
    }

    // The damage overlay was a separate render pass before 1.15.
    public VertexConsumer overlayCoords(int overlay) { return this; }

    public VertexConsumer uv2(int light) {
        out.uv2(light >>> 16, light & 65535);
        return this;
    }

    public VertexConsumer normal(Matrix3f matrix, float x, float y, float z) {
        if (outline) return this;
        matrix.transform(vector.set(x, y, z)).normalize();
        return normal(vector.x, vector.y, vector.z);
    }

    public VertexConsumer normal(float x, float y, float z) {
        out.normal(x, y, z);
        return this;
    }

    public void endVertex() { out.endVertex(); }
}
