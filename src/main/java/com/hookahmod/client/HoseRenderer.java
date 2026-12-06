package com.hookahmod.client;

import com.hookahmod.HookahMod;
import com.hookahmod.item.HookahHoseType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

final class HoseRenderer {
    private static final ResourceLocation SHORT_BRAID = HookahMod.id("textures/entity/hookah_hose.png");
    private static final ResourceLocation LONG_BRAID = HookahMod.id("textures/entity/hookah_hose_long.png");
    static final float RADIUS = 0.052F;
    static final int SIDES = 8;
    private static final double EPS = 1.0E-6;
    private static final float BRAID_U = 24F / 32F;
    private static final double[] COS = new double[SIDES];
    private static final double[] SIN = new double[SIDES];

    static {
        for (int i = 0; i < SIDES; i++) {
            double angle = 2.0 * Math.PI * i / SIDES;
            COS[i] = Math.cos(angle);
            SIN[i] = Math.sin(angle);
        }
        HookahMod.LOGGER.debug("Initialized hose mesh sides={} radius={} shortTexture={} longTexture={}",
                SIDES, RADIUS, SHORT_BRAID, LONG_BRAID);
    }

    private HoseRenderer() {}

    static ResourceLocation texture(HookahHoseType type) {
        return switch (type) {
            case SHORT -> SHORT_BRAID;
            case LONG -> LONG_BRAID;
            case NONE -> throw new IllegalArgumentException("An empty hose slot has no braid texture");
        };
    }

    private record Knot(Vec3 center, double length) {}

    static void draw(PoseStack pose, VertexConsumer vertices, HoseCurve curve, int light) {
        draw(pose, vertices, curve, light, null);
    }

    static void draw(PoseStack pose, VertexConsumer vertices, HoseCurve curve, int light, HoseGround ground) {
        // A multiple of four places a ring exactly at the join with the socket bend (t = 0.25).
        int spans = 4 * Mth.clamp((int) Math.ceil(curve.estimatedLength() * 2.25), 5, 24);
        List<Knot> knots = new ArrayList<>(spans + 3);
        knots.add(new Knot(curve.start(), 0.0));
        for (int i = 1; i <= spans; i++) {
            Knot previous = knots.getLast();
            Vec3 next = curve.point((double) i / spans);
            if (ground != null && i < spans) next = ground.support(next);
            double distance = next.distanceTo(previous.center);
            if (distance > EPS) knots.add(new Knot(next, previous.length + distance));
        }
        if (knots.size() < 2) return;

        double length = knots.getLast().length;
        double cuff = Math.min(RADIUS * 2.4, length * 0.20);
        splitAt(knots, cuff);
        splitAt(knots, length - cuff);
        // U maps the full circumference to 24 pixels and V maps one repeat to 16 pixels.
        double repeat = 2.0 * Math.PI * RADIUS * 16.0 / 24.0;
        Frame previous = null;
        PoseStack.Pose transform = pose.last();
        for (int i = 0; i < knots.size(); i++) {
            Knot knot = knots.get(i);
            Vec3 before = knots.get(Math.max(0, i - 1)).center;
            Vec3 after = knots.get(Math.min(knots.size() - 1, i + 1)).center;
            Vec3 forward = unit(after.subtract(knot.center));
            Vec3 backward = unit(knot.center.subtract(before));
            Vec3 tangent = unit(forward.add(backward));
            if (tangent == Vec3.ZERO) tangent = forward == Vec3.ZERO ? backward : forward;
            // Parallel-transport the cross-section, including across vertical sections.
            Vec3 right;
            if (previous == null) {
                Vec3 reference = Math.abs(tangent.y) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(0, 0, 1);
                right = unit(tangent.cross(reference));
            } else {
                right = unit(previous.right.subtract(tangent.scale(previous.right.dot(tangent))));
                if (right == Vec3.ZERO) right = unit(tangent.cross(previous.up));
            }
            double fromEnd = Math.min(knot.length, length - knot.length);
            double radius = RADIUS * (1.0 + 0.18 * Mth.clamp((cuff - fromEnd) / (RADIUS * 0.5), 0.0, 1.0));
            Frame current = new Frame(knot, tangent, right, right.cross(tangent), radius);
            if (previous == null) {
                cap(transform, vertices, current, true, light);
            } else {
                double midpoint = (previous.knot.length + knot.length) * 0.5;
                boolean ferrule = midpoint < cuff || midpoint > length - cuff;
                double start = midpoint < cuff ? 0.0 : length - cuff;
                float v0 = (float) (ferrule ? (previous.knot.length - start) / cuff : previous.knot.length / repeat);
                float v1 = (float) (ferrule ? (knot.length - start) / cuff : knot.length / repeat);
                strip(transform, vertices, previous, current, ferrule, v0, v1, light);
            }
            previous = current;
        }
        cap(transform, vertices, previous, false, light);
    }

    private static Vec3 unit(Vec3 vector) {
        double length = vector.length();
        return length < EPS ? Vec3.ZERO : vector.scale(1.0 / length);
    }

    private static void splitAt(List<Knot> knots, double length) {
        for (int i = 1; i < knots.size(); i++) {
            Knot a = knots.get(i - 1);
            Knot b = knots.get(i);
            if (b.length < length) continue;
            if (length - a.length > EPS && b.length - length > EPS) {
                double t = (length - a.length) / (b.length - a.length);
                knots.add(i, new Knot(a.center.lerp(b.center, t), length));
            }
            return;
        }
    }

    private record Frame(Knot knot, Vec3 tangent, Vec3 right, Vec3 up, double radius) {
        void vertex(PoseStack.Pose pose, VertexConsumer vertices, int side, float u, float v,
                    int light, int capNormal) {
            int index = side % SIDES;
            float nx = (float) (right.x * COS[index] + up.x * SIN[index]);
            float ny = (float) (right.y * COS[index] + up.y * SIN[index]);
            float nz = (float) (right.z * COS[index] + up.z * SIN[index]);
            Vec3 center = knot.center;
            vertices.addVertex(pose.pose(), (float) (center.x + nx * radius),
                            (float) (center.y + ny * radius), (float) (center.z + nz * radius))
                    .setColor(255, 255, 255, 255).setUv(u, v)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                    .setNormal(pose, capNormal == 0 ? nx : (float) tangent.x * capNormal,
                            capNormal == 0 ? ny : (float) tangent.y * capNormal,
                            capNormal == 0 ? nz : (float) tangent.z * capNormal);
        }
    }

    private static void strip(PoseStack.Pose pose, VertexConsumer vertices, Frame a, Frame b,
                              boolean ferrule, float v0, float v1, int light) {
        float first = ferrule ? BRAID_U : 0F;
        float width = ferrule ? 1F - BRAID_U : BRAID_U;
        for (int side = 0; side < SIDES; side++) {
            float u0 = first + width * side / SIDES;
            float u1 = first + width * (side + 1) / SIDES;
            a.vertex(pose, vertices, side, u0, v0, light, 0);
            b.vertex(pose, vertices, side, u0, v1, light, 0);
            b.vertex(pose, vertices, side + 1, u1, v1, light, 0);
            a.vertex(pose, vertices, side + 1, u1, v0, light, 0);
        }
    }

    private static void cap(PoseStack.Pose pose, VertexConsumer vertices, Frame end, boolean start, int light) {
        // Three coplanar quads exactly fill the octagonal end using its existing rim vertices.
        for (int i = 1; i < SIDES - 2; i += 2) {
            capVertex(pose, vertices, end, 0, start, light);
            capVertex(pose, vertices, end, start ? i : i + 2, start, light);
            capVertex(pose, vertices, end, i + 1, start, light);
            capVertex(pose, vertices, end, start ? i + 2 : i, start, light);
        }
    }

    private static void capVertex(PoseStack.Pose pose, VertexConsumer vertices, Frame ring, int side,
                                  boolean start, int light) {
        ring.vertex(pose, vertices, side, (float) (0.875 + 0.10 * COS[side]),
                (float) (0.50 + 0.15 * SIN[side]), light, start ? -1 : 1);
    }
}
