package com.hookahmod.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hookahmod.HookahMod;
import com.hookahmod.block.CharcoalBriquette;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HookahModelLayoutTest {
    @Test
    void coalCornersAndRestingHoseMatchTheEditableModel() throws IOException {
        String path = "/hookah.bbmodel";
        Map<String, JsonObject> meshes = new HashMap<>();
        try (var source = getClass().getResourceAsStream(path)) {
            assertNotNull(source, "Missing editable reference model " + path);
            var project = JsonParser.parseReader(new InputStreamReader(source, StandardCharsets.UTF_8)).getAsJsonObject();
            for (var entry : project.getAsJsonArray("elements")) {
                JsonObject element = entry.getAsJsonObject();
                if (element.get("type").getAsString().equals("mesh")) meshes.put(element.get("name").getAsString(), element);
            }
        }
        var names = List.of("Нижний брикет", "Средний брикет", "Верхний брикет");
        assertEquals(names.size(), CharcoalBriquette.STACK.size());
        for (int i = 0; i < names.size(); i++) {
            var piece = CharcoalBriquette.STACK.get(i);
            JsonObject mesh = meshes.get(names.get(i));
            for (var key : mesh.getAsJsonObject("vertices").keySet()) {
                var local = new Vec3(key.charAt(1) == '0' ? -piece.halfWidth() : piece.halfWidth(),
                        key.charAt(2) == '0' ? 0 : piece.height(), key.charAt(3) == '0' ? -piece.halfDepth() : piece.halfDepth());
                Vec3 rendered = new Vec3(piece.rotation().transform(local.toVector3f())).add(.5, piece.baseY(), .5);
                assertEquals(0, rendered.scale(16).distanceTo(editorPoint(mesh, key)), 0.00002, names.get(i) + " " + key);
            }
        }

        JsonObject hose = meshes.get("Короткий шланг");
        HoseCurve curve = HoseCurve.hanging(HoseCurve.PORT, HoseCurve.WEST);
        assertEquals(0, curve.start().scale(16).distanceTo(editorPoint(hose, "cap0_center")), 0.00002);
        int rings = 0;
        while (hose.getAsJsonObject("vertices").has("r" + rings + "s0")) {
            Vec3 center = Vec3.ZERO;
            for (int side = 0; side < HoseRenderer.SIDES; side++) center = center.add(editorPoint(hose, "r" + rings + "s" + side));
            center = center.scale(1.0 / HoseRenderer.SIDES);
            // The curve runs outwards along -X; invert X to compare the same point on the editor mesh.
            double lo = 0, hi = 1;
            for (int step = 0; step < 32; step++) {
                double t = (lo + hi) / 2;
                if (curve.point(t).x * 16 > center.x) lo = t; else hi = t;
            }
            assertEquals(0, curve.point((lo + hi) / 2).scale(16).distanceTo(center), 0.00003, "Hose ring " + rings);
            rings++;
        }
        assertTrue(rings > 2);
        assertEquals(0, curve.end().scale(16).distanceTo(editorPoint(hose, "cap" + (rings - 1) + "_center")), 0.00002);
        HookahMod.LOGGER.debug("Verified authored attachment geometry source={} briquettes={} hoseRings={}", path, names.size(), rings);
    }

    private static Vec3 editorPoint(JsonObject mesh, String vertex) {
        Vec3 degrees = vector(mesh.getAsJsonArray("rotation"));
        var rotation = new Quaternionf().rotationZYX((float) Math.toRadians(degrees.z),
                (float) Math.toRadians(degrees.y), (float) Math.toRadians(degrees.x));
        Vec3 local = vector(mesh.getAsJsonObject("vertices").getAsJsonArray(vertex));
        return new Vec3(rotation.transform(local.toVector3f())).add(vector(mesh.getAsJsonArray("origin")));
    }

    private static Vec3 vector(JsonArray values) {
        return new Vec3(values.get(0).getAsDouble(), values.get(1).getAsDouble(), values.get(2).getAsDouble());
    }
}
