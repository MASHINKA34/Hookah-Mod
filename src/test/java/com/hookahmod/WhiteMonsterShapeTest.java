package com.hookahmod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.hookahmod.block.WhiteMonsterBlock;
import com.hookahmod.registry.ModBlocks;
import com.mojang.math.Transformation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.TransformationHelper;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.joml.Vector4f;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(EphemeralTestServerProvider.class)
class WhiteMonsterShapeTest {
    private static final Gson JSON = new GsonBuilder()
            .registerTypeAdapter(Transformation.class, new TransformationHelper.Deserializer()).create();

    @Test
    void bottomRingMatchesTheLidInTheMesh() throws IOException {
        String path = "/assets/hookahmod/models/block/white_monster/can.obj";
        var bottom = new HashSet<Vec3>();
        var lid = new HashSet<Vec3>();
        try (var source = getClass().getResourceAsStream(path)) {
            assertNotNull(source, path);
            var reader = new BufferedReader(new InputStreamReader(source, StandardCharsets.UTF_8));
            for (String line; (line = reader.readLine()) != null;) {
                if (!line.startsWith("v ")) continue;
                var vertex = line.split("\\s+");
                double height = Double.parseDouble(vertex[2]);
                assertTrue(height >= 0 && height <= 11.0 / 16, line);
                var point = new Vec3(Double.parseDouble(vertex[1]), 0, Double.parseDouble(vertex[3]));
                if (height == 0) bottom.add(point);
                if (height == 11.0 / 16) lid.add(point);
            }
        }
        assertEquals(16, lid.size());
        assertEquals(lid, bottom);
        HookahMod.LOGGER.debug("Verified stacked can contact mesh={} rimVertices={}", path, lid.size());
    }

    @Test
    void placedCansMeetAtTheRimAndFollowTheModel(MinecraftServer server) throws IOException {
        var level = server.overworld();
        for (var block : List.of(ModBlocks.WHITE_MONSTER, ModBlocks.EMPTY_WHITE_MONSTER)) {
            var id = BuiltInRegistries.BLOCK.getKey(block.get());
            assertEquals(HookahMod.MOD_ID, id.getNamespace());
            String name = id.getPath();
            var base = model("item/" + name).getAsJsonObject("base");
            assertTrue(transform(base).isIdentity(), "Keep the original handheld size");
            for (int count = 1; count <= 3; count++) {
                var state = block.get().defaultBlockState().setValue(WhiteMonsterBlock.COUNT, count);
                var shape = state.getShape(level, BlockPos.ZERO);
                var collision = state.getCollisionShape(level, BlockPos.ZERO);
                assertEquals(0, collision.min(Direction.Axis.Y), 1e-6);
                assertEquals(1, collision.max(Direction.Axis.Y), 1e-6);
                if (count == 2) {
                    assertNull(shape.clip(new Vec3(.5, 1.1, .5), new Vec3(.5, 0, .5), BlockPos.ZERO),
                            "The gap between adjacent cans must stay clear");
                }
                var cans = count == 1 ? List.of(model("block/" + name))
                        : model("block/" + name + "_" + count).getAsJsonObject("children")
                                .entrySet().stream().map(e -> e.getValue().getAsJsonObject()).toList();
                assertEquals(count, cans.size());
                for (var can : cans) {
                    var placement = transform(can).blockCenterToCorner();
                    var bottom = new Vector4f(.5f, 0, .5f, 1);
                    var rim = new Vector4f(.5f, 11f / 16, .5f, 1);
                    var wall = new Vector4f(.5f + 2.25f / 16, 5f / 16, .5f, 1);
                    placement.transformPosition(bottom);
                    placement.transformPosition(rim);
                    placement.transformPosition(wall);
                    assertEquals(0, bottom.y, 1e-6);
                    assertEquals(bottom.y + 1, rim.y, 1e-6);

                    var center = new Vec3(bottom.x, wall.y, bottom.z);
                    var top = shape.clip(center.add(0, 1, 0), center, BlockPos.ZERO);
                    assertNotNull(top);
                    assertEquals(Direction.UP, top.getDirection());
                    assertEquals(rim.y, top.getLocation().y, 1e-6);
                    var side = shape.clip(center.add(.22, 0, 0), center, BlockPos.ZERO);
                    assertNotNull(side);
                    assertEquals(wall.x, side.getLocation().x, 1e-6);
                    var neck = new Vec3(center.x, 10.4 / 11, center.z);
                    var shoulder = shape.clip(neck.add(.22, 0, 0), neck, BlockPos.ZERO);
                    assertNotNull(shoulder);
                    assertEquals(center.x + 1.87 / 11, shoulder.getLocation().x, 1e-6);
                    var corner = center.add(.16, 0, .16);
                    assertNull(shape.clip(corner.add(0, 1, 0), corner, BlockPos.ZERO), "Square corner selected");
                    assertTrue(collision.toAabbs().stream().noneMatch(box -> box.contains(corner)));
                    assertTrue(collision.toAabbs().stream().anyMatch(box -> box.contains(center)));
                }
                HookahMod.LOGGER.debug("Verified can model, selection and collision block={} count={}", name, count);
            }
        }
    }

    private static Transformation transform(JsonObject model) throws IOException {
        if (model.has("transform")) return JSON.fromJson(model.get("transform"), Transformation.class);
        String parent = model.get("parent").getAsString();
        if (!parent.startsWith("hookahmod:")) return Transformation.identity();
        return transform(model(parent.substring("hookahmod:".length())));
    }

    private static JsonObject model(String name) throws IOException {
        String path = "/assets/hookahmod/models/" + name + ".json";
        try (var source = WhiteMonsterShapeTest.class.getResourceAsStream(path)) {
            assertNotNull(source, path);
            return JSON.fromJson(new InputStreamReader(source, StandardCharsets.UTF_8), JsonObject.class);
        }
    }
}
