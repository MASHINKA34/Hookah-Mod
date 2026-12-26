package com.hookahmod.client;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.hookahmod.HookahMod;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

// A new cache is constructed for every resource reload. The same file can back several block states.
final class ObjGeometry {
    interface Resources {
        BufferedReader open(String location) throws IOException;
    }

    interface Sink {
        void quad(String texture, float[] normal, float[] vertices);
    }

    private static final class Part {
        String model;
        String texture;
        Set<String> hidden;
        boolean flipV;
        float[] origin;
        float[] translation;
        float scale;
    }

    private static final class Face {
        String group;
        String texture;
        float[] normal;
        final float[] vertices = new float[20];
    }

    private final Map<String, Part[]> models;
    private final Resources resources;
    private final Map<String, List<Face>> cache = new HashMap<>();

    ObjGeometry(Resources resources) {
        this.resources = resources;
        long start = System.nanoTime();
        try (BufferedReader input = resources.open("hookahmod:obj_models.json")) {
            models = new Gson().fromJson(input, new TypeToken<Map<String, Part[]>>() {}.getType());
            HookahMod.LOGGER.info("Loaded Hookahs OBJ layouts count={} durationMs={}",
                    models.size(), (System.nanoTime() - start) / 1_000_000);
        } catch (IOException | RuntimeException error) {
            HookahMod.LOGGER.error("Failed to load hookahmod:obj_models.json", error);
            throw new IllegalStateException(error);
        }
    }

    boolean contains(String path) {
        return models.containsKey(path);
    }

    void bake(String path, Sink sink) {
        long start = System.nanoTime();
        int count = 0;
        for (Part part : models.get(path)) {
            for (Face face : cache.computeIfAbsent(part.model, this::read)) {
                if (part.hidden.contains(face.group)) continue;
                float[] vertices = face.vertices.clone();
                for (int i = 0; i < vertices.length; i += 5) {
                    for (int axis = 0; axis < 3; axis++) {
                        float pivot = .5f + part.origin[axis];
                        vertices[i + axis] = (vertices[i + axis] - pivot) * part.scale + pivot + part.translation[axis];
                    }
                    if (part.flipV) vertices[i + 4] = 1 - vertices[i + 4];
                }
                sink.quad("#can".equals(face.texture) ? part.texture : face.texture, face.normal, vertices);
                count++;
            }
        }
        HookahMod.LOGGER.debug("Baked OBJ model={} quads={} durationMs={}", path, count, (System.nanoTime() - start) / 1_000_000);
    }

    private List<Face> read(String file) {
        long start = System.nanoTime();
        List<float[]> positions = new ArrayList<>(), uvs = new ArrayList<>(), normals = new ArrayList<>();
        List<Face> faces = new ArrayList<>();
        Map<String, String> materials = new HashMap<>();
        String group = "", texture = null;
        int lineNumber = 0;
        try (BufferedReader input = resources.open(file)) {
            String line;
            while ((line = input.readLine()) != null) {
                lineNumber++;
                String[] words = line.trim().split("\\s+");
                switch (words[0]) {
                    case "mtllib":
                        readMaterials(file.substring(0, file.lastIndexOf('/') + 1) + words[1], materials);
                        break;
                    case "v": positions.add(vector(words)); break;
                    case "vt": uvs.add(vector(words)); break;
                    case "vn": normals.add(vector(words)); break;
                    case "o": group = words[1]; break;
                    case "usemtl": texture = materials.get(words[1]); break;
                    case "f":
                        if (texture == null || words.length < 4 || words.length > 5) {
                            throw new IOException("Expected a textured triangle or quad: " + line);
                        }
                        Face face = new Face();
                        face.texture = texture;
                        face.group = group;
                        for (int i = 0; i < 4; i++) {
                            String[] indices = words[Math.min(i + 1, words.length - 1)].split("/");
                            System.arraycopy(positions.get(Integer.parseInt(indices[0]) - 1), 0, face.vertices, 5 * i, 3);
                            System.arraycopy(uvs.get(Integer.parseInt(indices[1]) - 1), 0, face.vertices, 5 * i + 3, 2);
                            face.normal = normals.get(Integer.parseInt(indices[2]) - 1);
                        }
                        faces.add(face);
                        break;
                }
            }
            if (faces.isEmpty()) throw new IOException("Empty OBJ mesh");
            HookahMod.LOGGER.info("Loaded OBJ file={} faces={} durationMs={}", file, faces.size(), (System.nanoTime() - start) / 1_000_000);
            return faces;
        } catch (IOException | RuntimeException error) {
            HookahMod.LOGGER.error("Cannot read OBJ file={} line={}", file, lineNumber, error);
            throw new IllegalStateException(error);
        }
    }

    private void readMaterials(String file, Map<String, String> materials) throws IOException {
        long start = System.nanoTime();
        try (BufferedReader input = resources.open(file)) {
            String line, name = "";
            while ((line = input.readLine()) != null) {
                String[] words = line.trim().split("\\s+");
                if ("newmtl".equals(words[0])) name = words[1];
                else if ("map_Kd".equals(words[0])) materials.put(name, words[1]);
            }
            HookahMod.LOGGER.debug("Loaded materials file={} count={} durationMs={}", file, materials.size(),
                    (System.nanoTime() - start) / 1_000_000);
        } catch (IOException | RuntimeException error) {
            HookahMod.LOGGER.error("Cannot read OBJ materials file={}", file, error);
            throw error;
        }
    }

    private static float[] vector(String[] words) {
        return new float[] {Float.parseFloat(words[1]), Float.parseFloat(words[2]),
                words.length > 3 ? Float.parseFloat(words[3]) : 0};
    }
}
