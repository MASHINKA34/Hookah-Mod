package com.hookahmod.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hookahmod.HookahMod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** The original mouthpiece uses per-face UVs, three rigid bones and two root Z rotations. */
final class MouthpieceGeometry {
    static final String GEOMETRY = "geo/item/hookah_mouthpiece.geo.json";
    static final String MOTION = "animations/item/hookah_mouthpiece.animation.json";
    static final String TEXTURE = "textures/item/hookah_mouthpiece.png";

    record Vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz) {}
    private record Frame(float tick, float angle) {}

    private enum Side {
        NORTH(0, 0, -1, 1, 0, 2, 3), SOUTH(0, 0, 1, 4, 5, 7, 6),
        WEST(-1, 0, 0, 0, 4, 6, 2), EAST(1, 0, 0, 5, 1, 3, 7),
        DOWN(0, -1, 0, 0, 1, 5, 4), UP(0, 1, 0, 6, 7, 3, 2);

        final Vector3f normal;
        final int[] corners;

        Side(int x, int y, int z, int... corners) {
            this.normal = new Vector3f(x, y, z);
            this.corners = corners;
        }
    }

    final List<Vertex> vertices;
    private final List<Frame> smoking;
    private final List<Frame> returning;

    MouthpieceGeometry(Reader model, Reader motion) {
        long start = System.nanoTime();
        var json = new JsonParser();
        var geometry = json.parse(model).getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        var info = geometry.getAsJsonObject("description");
        float width = info.get("texture_width").getAsFloat();
        float height = info.get("texture_height").getAsFloat();
        var mesh = new ArrayList<Vertex>();
        Map<String, Matrix4f> transforms = new HashMap<>();
        int cubes = 0;
        for (var element : geometry.getAsJsonArray("bones")) {
            var bone = element.getAsJsonObject();
            var transform = bone.has("parent") ? new Matrix4f(transforms.get(bone.get("parent").getAsString())) : new Matrix4f();
            rotate(transform, bone);
            transforms.put(bone.get("name").getAsString(), transform);
            for (var box : bone.getAsJsonArray("cubes")) {
                addBox(mesh, box.getAsJsonObject(), new Matrix4f(transform), width, height);
                cubes++;
            }
        }
        if (mesh.isEmpty()) throw new IllegalArgumentException("Empty mouthpiece geometry");
        vertices = List.copyOf(mesh);
        var animations = json.parse(motion).getAsJsonObject().getAsJsonObject("animations");
        smoking = frames(animations, "smoking");
        returning = frames(animations, "return");
        HookahMod.LOGGER.info("Loaded mouthpiece bones={} cubes={} quads={} animations=2 durationMs={}",
                transforms.size(), cubes, vertices.size() / 4, (System.nanoTime() - start) / 1_000_000);
    }

    private static Vector3f point(JsonArray v) {
        return new Vector3f(v.get(0).getAsFloat(), v.get(1).getAsFloat(), v.get(2).getAsFloat());
    }

    private static void rotate(Matrix4f pose, JsonObject part) {
        if (!part.has("rotation")) return;
        var pivot = point(part.getAsJsonArray("pivot"));
        var angle = point(part.getAsJsonArray("rotation")).mul((float) Math.PI / 180);
        pose.translate(-pivot.x, pivot.y, pivot.z).rotateZYX(angle.z, -angle.y, -angle.x)
                .translate(pivot.x, -pivot.y, -pivot.z);
    }

    private static void addBox(List<Vertex> mesh, JsonObject box, Matrix4f matrix, float width, float height) {
        rotate(matrix, box);
        var min = point(box.getAsJsonArray("origin"));
        var size = point(box.getAsJsonArray("size"));
        min.x = -min.x - size.x;
        for (var face : box.getAsJsonObject("uv").entrySet()) {
            var side = Side.valueOf(face.getKey().toUpperCase(java.util.Locale.ROOT));
            var normal = matrix.transformDirection(new Vector3f(side.normal));
            var coords = face.getValue().getAsJsonObject();
            var uv = coords.getAsJsonArray("uv");
            var span = coords.getAsJsonArray("uv_size");
            for (int i = 0; i < 4; i++) {
                int corner = side.corners[i];
                var vertex = new Vector3f(min).add((corner & 1) == 0 ? 0 : size.x,
                        (corner & 2) == 0 ? 0 : size.y, (corner & 4) == 0 ? 0 : size.z);
                matrix.transformPosition(vertex).div(16);
                float u = uv.get(0).getAsFloat() + (i == 1 || i == 2 ? span.get(0).getAsFloat() : 0);
                float v = uv.get(1).getAsFloat() + (i < 2 ? span.get(1).getAsFloat() : 0);
                mesh.add(new Vertex(vertex.x, vertex.y, vertex.z, u / width, v / height, normal.x, normal.y, normal.z));
            }
        }
    }

    private static List<Frame> frames(JsonObject motion, String name) {
        var rotation = motion.getAsJsonObject("animation.hookah_mouthpiece." + name)
                .getAsJsonObject("bones").getAsJsonObject("bone").getAsJsonObject("rotation");
        var sorted = new TreeMap<Float, Frame>();
        for (var key : rotation.entrySet()) {
            float tick = 20 * Float.parseFloat(key.getKey());
            sorted.put(tick, new Frame(tick, key.getValue().getAsJsonArray().get(2).getAsFloat()));
        }
        if (sorted.size() < 2) throw new IllegalArgumentException("Missing mouthpiece keyframes: " + name);
        return List.copyOf(sorted.values());
    }

    float angle(boolean drawing, float elapsed) {
        var frames = drawing ? smoking : returning;
        Frame previous = frames.get(0);
        if (elapsed < 0) return 0;
        for (int i = 1; i < frames.size(); i++) {
            var next = frames.get(i);
            if (elapsed < next.tick) {
                float t = (elapsed - previous.tick) / (next.tick - previous.tick);
                return previous.angle + (next.angle - previous.angle) * t;
            }
            previous = next;
        }
        return previous.angle;
    }
}
