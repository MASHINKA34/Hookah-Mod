package com.hookahmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class HoseRendererTest {
    @Test
    void everyFaceHasASharedEdgeIncludingBendsFerrulesAndCaps() {
        Vec3 port = HoseCurve.PORT;
        for (Vec3 end : List.of(port.add(0, -0.02, 0), port.add(0, 4, 0),
                port.add(-4, 0, 0), port.add(6, 0.1, 0), port.add(0.1, 0.2, 10), port.add(-63, 1, 1))) {
            HoseCurve curve = HoseCurve.held(port, HoseCurve.WEST, end, HoseCurve.DOWN,
                    new Vec3(0.16, -0.12, 0.05), 10, 1);
            assertWatertight(curve);
        }
        assertWatertight(HoseCurve.hanging(port, HoseCurve.WEST));
        Vec3 hand = port.add(-3.0, -0.5, 0.3);
        HoseCurve equipped = HoseCurve.held(port, HoseCurve.WEST, hand, HoseCurve.DOWN,
                Vec3.ZERO, 5, 1, HoseCurve.DOWN);
        assertWatertight(equipped);
        assertEquals(hand, equipped.point(1));
        assertTrue(equipped.point(0.999).subtract(hand).normalize().dot(HoseCurve.DOWN) > 0.999);
        Capture empty = capture(new HoseCurve(port, port, port, port, Vec3.ZERO));
        assertTrue(empty.points.isEmpty());
    }

    private static void assertWatertight(HoseCurve curve) {
        Capture mesh = capture(curve);
        assertTrue(mesh.points.size() > 100);
        assertEquals(0, mesh.points.size() % 4);
        Map<Edge, Integer> edges = new HashMap<>();
        for (int face = 0; face < mesh.points.size(); face += 4) {
            for (int side = 0; side < 4; side++) {
                Vec3 a = mesh.points.get(face + side), b = mesh.points.get(face + (side + 1) % 4);
                assertNotEquals(a, b, "Collapsed quad on " + curve);
                edges.merge(Edge.between(a, b), 1, Integer::sum);
                assertEquals(1.0, mesh.normals.get(face + side).length(), 1.0E-5);
            }
        }
        assertTrue(edges.values().stream().allMatch(count -> count == 2),
                "Every edge on this closed tube must belong to exactly two faces: " + curve);
    }

    private record Edge(Vec3 a, Vec3 b) {
        static Edge between(Vec3 a, Vec3 b) {
            int order = Double.compare(a.x, b.x);
            if (order == 0) order = Double.compare(a.y, b.y);
            if (order == 0) order = Double.compare(a.z, b.z);
            return order <= 0 ? new Edge(a, b) : new Edge(b, a);
        }
    }

    @Test
    void braidDensityIsMeasuredInBlocksAndAllFacesWindOutward() {
        for (double length : List.of(1.0, 5.0, 10.0, 64.0)) {
            Vec3 end = new Vec3(0, length, 0);
            Capture mesh = capture(new HoseCurve(Vec3.ZERO, end.scale(0.33), end.scale(0.67), end, Vec3.ZERO));
            int checked = 0;
            for (int face = 0; face < mesh.points.size(); face += 4) {
                Vec3 a = mesh.points.get(face), b = mesh.points.get(face + 1), c = mesh.points.get(face + 2);
                assertTrue(b.subtract(a).cross(c.subtract(a)).dot(mesh.normals.get(face)) > 0, "Inward face");
                if (mesh.u.get(face) == 0F) {
                    double repeats = mesh.v.get(face + 1) - mesh.v.get(face);
                    assertEquals(2 * Math.PI * HoseRenderer.RADIUS * 16.0 / 24.0, (b.y - a.y) / repeats, 0.001);
                    checked++;
                }
            }
            assertTrue(checked > 3);
        }
    }

    @Test
    void sagAndSpringRespectTensionTickTimeAndPinnedEnds() {
        Vec3 port = HoseCurve.PORT;
        Vec3 hand = port.add(-2.0, 0, 0);
        HoseCurve loose = HoseCurve.held(port, HoseCurve.WEST, hand, HoseCurve.DOWN, Vec3.ZERO, 5, 1);
        HoseCurve tight = HoseCurve.held(port, HoseCurve.WEST, hand, HoseCurve.DOWN, Vec3.ZERO, 2, 1);
        assertEquals(port, loose.point(0));
        assertEquals(hand, loose.point(1));
        assertTrue(loose.point(0.5).y < tight.point(0.5).y - 0.15);
        HoseMotion motion = new HoseMotion();
        Object source = new Object();
        UUID holder = UUID.randomUUID();
        assertEquals(Vec3.ZERO, motion.offset(source, holder, 40, 1, hand));
        Vec3 moving = hand.add(0.18, 0, 0);
        Vec3 lag = motion.offset(source, holder, 41, 1, moving);
        assertTrue(lag.x < -0.04);
        assertEquals(lag, motion.offset(source, holder, 41, 1, moving));
        assertEquals(lag.x * 0.5, motion.offset(source, holder, 41, 0.5F, moving).x, 1.0E-9);
        for (int tick = 42; tick <= 80; tick++) {
            lag = motion.offset(source, holder, tick, 1, moving);
        }
        assertTrue(lag.length() < 0.0001);
        assertEquals(Vec3.ZERO, motion.offset(source, holder, 81, 1, moving.add(10, 0, 0)));
        motion.release(source);
        assertEquals(Vec3.ZERO, motion.offset(source, holder, 82, 1, hand));
    }

    @Test
    void pullingAcrossOrAboveTheSocketCannotPinchTheElbowAtLongRange() {
        Vec3 start = HoseCurve.PORT;
        for (Vec3 direction : List.of(new Vec3(1, 0, 0), new Vec3(0, 1, 0), new Vec3(0, 0, 1))) {
            HoseCurve curve = HoseCurve.held(start, HoseCurve.WEST, start.add(direction.scale(64)),
                    HoseCurve.DOWN, Vec3.ZERO, 64, 1);
            for (int i = 1; i < 50; i++) {
                Vec3 a = curve.point((i - 1) / 200.0), b = curve.point(i / 200.0), c = curve.point((i + 1) / 200.0);
                double twiceArea = b.subtract(a).cross(c.subtract(a)).length();
                if (twiceArea > 1.0E-9) {
                    double radius = a.distanceTo(b) * b.distanceTo(c) * c.distanceTo(a) / (2 * twiceArea);
                    assertTrue(radius > 3 * HoseRenderer.RADIUS, "Elbow kinked at t=" + i / 200.0);
                }
            }
        }
    }

    private static Capture capture(HoseCurve curve) {
        Capture mesh = new Capture();
        HoseRenderer.draw(new PoseStack(), mesh, curve, 0);
        return mesh;
    }

    private static final class Capture implements VertexConsumer {
        final List<Vec3> points = new ArrayList<>();
        final List<Vec3> normals = new ArrayList<>();
        final List<Float> u = new ArrayList<>(), v = new ArrayList<>();

        public VertexConsumer addVertex(float x, float y, float z) { points.add(new Vec3(x, y, z)); return this; }
        public VertexConsumer setColor(int r, int g, int b, int a) { return this; }
        public VertexConsumer setUv(float x, float y) { u.add(x); v.add(y); return this; }
        public VertexConsumer setUv1(int x, int y) { return this; }
        public VertexConsumer setUv2(int x, int y) { return this; }
        public VertexConsumer setNormal(float x, float y, float z) { normals.add(new Vec3(x, y, z)); return this; }
    }
}
