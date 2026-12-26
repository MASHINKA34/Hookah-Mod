package com.hookahmod.block;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hookahmod.HookahMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.ArrayVoxelShape;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.TreeSet;
import java.util.function.UnaryOperator;

/** Faceted profile in sixteenths of a block. Physics uses small axis-aligned slices;
 * the selection outline uses the original edges of the same solids. */
public final class HookahShape {
    private static final String PROFILE = "/data/hookahmod/geometry/hookah.json";
    private static final double EPS = 1.0e-8;
    private static final EnumMap<Direction, HookahShape[]> SHAPES = load();

    private final VoxelShape lower;
    private final VoxelShape upper;
    private final List<Edge> edges;

    public record Edge(Vec3 a, Vec3 b, Vec3 firstNormal, Vec3 secondNormal, Vec3 direction) {
        private Edge(Vec3 a, Vec3 b, Vec3 firstNormal, Vec3 secondNormal) {
            this(a, b, firstNormal, secondNormal, b.subtract(a).normalize());
        }

        public boolean silhouettes(Vec3 eye) {
            return (eye.dot(firstNormal) > a.dot(firstNormal)) != (eye.dot(secondNormal) > a.dot(secondNormal));
        }
    }

    private record Plane(Vec3 normal, double distance) {}

    private record Part(List<Edge> edges, List<Plane> planes, List<AABB> slices, AABB bounds) {}

    private HookahShape(List<Part> parts) {
        lower = cell(parts, 0);
        upper = cell(parts, 1);
        edges = parts.stream().flatMap(part -> part.edges.stream()).toList();
    }

    public static HookahShape of(Direction facing, boolean coal) {
        return SHAPES.get(facing)[coal ? 1 : 0];
    }

    public VoxelShape lower() { return lower; }
    public VoxelShape upper() { return upper; }
    public List<Edge> edges() { return edges; }

    private static EnumMap<Direction, HookahShape[]> load() {
        long start = System.nanoTime();
        var result = new EnumMap<Direction, HookahShape[]>(Direction.class);
        try (var stream = HookahShape.class.getResourceAsStream(PROFILE)) {
            if (stream == null) throw new IOException("Missing hookah profile " + PROFILE);
            JsonObject data = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            List<Part> body = new ArrayList<>();
            for (JsonElement entry : data.getAsJsonArray("body")) body.add(station(entry.getAsJsonArray(), p -> p));
            for (JsonElement entry : data.getAsJsonArray("rim")) {
                JsonArray row = entry.getAsJsonArray();
                Vec3 pivot = vector(row.get(2));
                Quaterniond rotation = new Quaterniond().rotationY(Math.toRadians(row.get(3).getAsDouble()));
                body.add(box(vector(row.get(0)), vector(row.get(1)), p -> rotate(p.subtract(pivot), rotation).add(pivot)));
            }
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                List<Part> parts = new ArrayList<>(body);
                for (JsonElement entry : data.getAsJsonArray("port")) {
                    parts.add(station(entry.getAsJsonArray(), p -> orient(new Vec3(p.y, 23.5 - p.x, p.z), facing)));
                }
                HookahShape empty = new HookahShape(parts);
                for (CharcoalBriquette piece : CharcoalBriquette.STACK) parts.add(coal(piece, facing));
                result.put(facing, new HookahShape[]{empty, new HookahShape(parts)});
            }
            HookahMod.LOGGER.debug("Baked hookah selection and collision profile={} facings={} fixedParts={} coalPieces={} durationMs={}",
                    PROFILE, result.size(), body.size(), CharcoalBriquette.STACK.size(), (System.nanoTime()-start)/1_000_000);
            return result;
        } catch (IOException | RuntimeException error) {
            HookahMod.LOGGER.error("Could not bake hookah selection and collision profile={}", PROFILE, error);
            throw new IllegalStateException("Invalid hookah geometry " + PROFILE, error);
        }
    }

    private static Vec3 vector(JsonElement element) {
        JsonArray v = element.getAsJsonArray();
        return new Vec3(v.get(0).getAsDouble(), v.get(1).getAsDouble(), v.get(2).getAsDouble());
    }

    private static Vec3 rotate(Vec3 p, Quaterniond rotation) {
        Vector3d v = rotation.transform(new Vector3d(p.x, p.y, p.z));
        return new Vec3(v.x, v.y, v.z);
    }

    private static Vec3 orient(Vec3 point, Direction facing) {
        return switch (facing) {
            case EAST -> new Vec3(16 - point.z, point.y, point.x);
            case SOUTH -> new Vec3(16 - point.x, point.y, 16 - point.z);
            case WEST -> new Vec3(point.z, point.y, 16 - point.x);
            default -> point;
        };
    }

    private static Part coal(CharcoalBriquette piece, Direction facing) {
        Quaterniond rotation = new Quaterniond(piece.rotation());
        return box(new Vec3(-piece.halfWidth(), 0, -piece.halfDepth()).scale(16),
                new Vec3(piece.halfWidth(), piece.height(), piece.halfDepth()).scale(16),
                p -> orient(rotate(p, rotation).add(8, piece.baseY() * 16, 8), facing));
    }

    private static Part station(JsonArray row, UnaryOperator<Vec3> transform) {
        double low = row.get(0).getAsDouble(), high = row.get(1).getAsDouble();
        double radius = row.get(2).getAsDouble(), flat = radius - row.get(3).getAsDouble();
        double[] x = {8-flat, 8+flat, 8+radius, 8+radius, 8+flat, 8-flat, 8-radius, 8-radius};
        double[] z = {8-radius, 8-radius, 8-flat, 8+flat, 8+radius, 8+radius, 8+flat, 8-flat};
        return prism(x, z, low, high, transform);
    }

    private static Part box(Vec3 a, Vec3 b, UnaryOperator<Vec3> transform) {
        return prism(new double[]{a.x,b.x,b.x,a.x}, new double[]{a.z,a.z,b.z,b.z}, a.y,b.y,transform);
    }

    private static Part prism(double[] x, double[] z, double low, double high, UnaryOperator<Vec3> transform) {
        int n = x.length;
        Vec3[] bottom = new Vec3[n], top = new Vec3[n];
        for (int i = 0; i < n; i++) {
            bottom[i] = transform.apply(new Vec3(x[i], low, z[i])).scale(1.0 / 16);
            top[i] = transform.apply(new Vec3(x[i], high, z[i])).scale(1.0 / 16);
        }
        Vec3 rise = top[0].subtract(bottom[0]).normalize();
        return section(bottom, top, rise, sideNormals(bottom, top), null, true);
    }

    /** Each column is a stack of horizontal rings in block coordinates, bottom first. */
    static HookahShape fromRings(Vec3[][]... columns) {
        List<Part> parts = new ArrayList<>();
        Vec3 up = new Vec3(0, 1, 0);
        for (Vec3[][] rings : columns) {
            Vec3[] previous = null;
            for (int i = 1; i < rings.length; i++) {
                Vec3[] side = sideNormals(rings[i-1], rings[i]);
                parts.add(section(rings[i-1], rings[i], up, side, previous, i == rings.length - 1));
                previous = side;
            }
        }
        return new HookahShape(parts);
    }

    private static Vec3[] sideNormals(Vec3[] bottom, Vec3[] top) {
        Vec3[] side = new Vec3[bottom.length];
        for (int i = 0; i < bottom.length; i++) {
            Vec3 along = bottom[(i+1) % bottom.length].subtract(bottom[i]);
            side[i] = top[i].subtract(bottom[i]).normalize().cross(along).normalize();
        }
        return side;
    }

    private static Part section(Vec3[] bottom, Vec3[] top, Vec3 rise, Vec3[] side, @Nullable Vec3[] below, boolean last) {
        int n = bottom.length;
        List<Plane> planes = new ArrayList<>(n + 2);
        planes.add(new Plane(rise, rise.dot(top[0])));
        planes.add(new Plane(rise.reverse(), -rise.dot(bottom[0])));
        for (int i = 0; i < n; i++) {
            planes.add(new Plane(side[i], side[i].dot(bottom[i])));
        }
        List<Edge> edges = new ArrayList<>(3*n);
        for (int i = 0; i < n; i++) {
            int next = (i+1) % n;
            // A shared ring separates two side faces, not a pair of exposed end caps.
            edges.add(new Edge(bottom[i], bottom[next], side[i], below == null ? rise.reverse() : below[i]));
            if (last) edges.add(new Edge(top[i], top[next], side[i], rise));
            edges.add(new Edge(top[i], bottom[i], side[i], side[(i+n-1) % n]));
        }
        AABB bounds = new AABB(bottom[0], top[0]);
        for (int i = 1; i < n; i++) bounds = bounds.minmax(new AABB(bottom[i], top[i]));
        return new Part(edges, planes, rasterize(bottom, top, planes), bounds);
    }

    /** At a fixed Y/Z each convex solid intersects a single X interval. Slice only where the
     * boundary slopes, keeping coordinates on a shared 1/128-block grid for compact unions. */
    private static List<AABB> rasterize(Vec3[] bottom, Vec3[] top, List<Plane> planes) {
        List<Vec3> vertices = new ArrayList<>(Arrays.asList(bottom));
        vertices.addAll(Arrays.asList(top));
        var ys = cuts(vertices, Direction.Axis.Y, planes);
        var zs = cuts(vertices, Direction.Axis.Z, planes);
        List<AABB> slices = new ArrayList<>();
        for (int j = 1; j < ys.size(); j++) {
            for (int k = 1; k < zs.size(); k++) {
                double y = (ys.get(j-1) + ys.get(j)) * .5, z = (zs.get(k-1) + zs.get(k)) * .5;
                double left = Double.NEGATIVE_INFINITY, right = Double.POSITIVE_INFINITY;
                for (Plane plane : planes) {
                    double distance = plane.distance - plane.normal.y * y - plane.normal.z * z;
                    if (Math.abs(plane.normal.x) < EPS) {
                        if (distance < -EPS) { right = Double.NEGATIVE_INFINITY; break; }
                    } else if (plane.normal.x > 0) {
                        right = Math.min(right, distance / plane.normal.x);
                    } else {
                        left = Math.max(left, distance / plane.normal.x);
                    }
                }
                if (snap(left) < snap(right)) {
                    slices.add(new AABB(snap(left), ys.get(j-1), zs.get(k-1), snap(right), ys.get(j), zs.get(k)));
                }
            }
        }
        return slices;
    }

    private static double snap(double value) { return Math.rint(value*128)/128; }

    private static List<Double> cuts(List<Vec3> vertices, Direction.Axis axis, List<Plane> planes) {
        var endpoints = new TreeSet<Double>();
        for (Vec3 point : vertices) endpoints.add(snap(axis.choose(point.x, point.y, point.z)));
        var result = new TreeSet<>(endpoints);
        boolean sloped = planes.stream().mapToDouble(p -> Math.abs(p.normal.get(axis)))
                .anyMatch(component -> component > EPS && component < 1 - EPS);
        if (sloped) {
            Double last = null;
            for (double end : endpoints) {
                if (last != null) {
                    int count = (int) Math.ceil((end - last) * 64);
                    for (int j = 1; j < count; j++) result.add(snap(last + (end-last)*j/count));
                }
                last = end;
            }
        }
        return List.copyOf(result);
    }

    private static VoxelShape cell(List<Part> parts, int floor) {
        List<List<Plane>> solids = new ArrayList<>();
        List<AABB> boxes = new ArrayList<>();
        for (Part part : parts) {
            if (part.bounds.maxY <= floor || part.bounds.minY >= floor + 1) continue;
            List<Plane> clipped = new ArrayList<>(part.planes);
            clipped.add(new Plane(new Vec3(0, -1, 0), -floor));
            clipped.add(new Plane(new Vec3(0, 1, 0), floor + 1));
            solids.add(clipped);
            for (AABB box : part.slices) {
                if (box.maxY > floor && box.minY < floor + 1) {
                    boxes.add(new AABB(box.minX, Math.max(0, box.minY - floor), box.minZ,
                            box.maxX, Math.min(1, box.maxY - floor), box.maxZ));
                }
            }
        }
        if (boxes.isEmpty()) return Shapes.empty();
        double[] xs = coordinates(boxes, Direction.Axis.X);
        double[] ys = coordinates(boxes, Direction.Axis.Y);
        double[] zs = coordinates(boxes, Direction.Axis.Z);
        var voxels = new BitSetDiscreteVoxelShape(xs.length - 1, ys.length - 1, zs.length - 1);
        for (AABB box : boxes) {
            int x0 = Arrays.binarySearch(xs, box.minX), x1 = Arrays.binarySearch(xs, box.maxX);
            int y0 = Arrays.binarySearch(ys, box.minY), y1 = Arrays.binarySearch(ys, box.maxY);
            int z0 = Arrays.binarySearch(zs, box.minZ), z1 = Arrays.binarySearch(zs, box.maxZ);
            for (int x = x0; x < x1; x++) {
                for (int y = y0; y < y1; y++) {
                    for (int z = z0; z < z1; z++) voxels.fill(x, y, z);
                }
            }
        }
        return new CellShape(voxels, xs, ys, zs, floor, solids);
    }

    private static double[] coordinates(List<AABB> boxes, Direction.Axis axis) {
        return boxes.stream().flatMapToDouble(box -> java.util.stream.DoubleStream.of(box.min(axis), box.max(axis)))
                .distinct().sorted().toArray();
    }

    /** Movement uses the packed voxel grid. Crosshair rays meet the actual angled faces. */
    private static final class CellShape extends ArrayVoxelShape {
        private final int floor;
        private final List<List<Plane>> solids;

        CellShape(BitSetDiscreteVoxelShape voxels, double[] xs, double[] ys, double[] zs,
                  int floor, List<List<Plane>> solids) {
            super(voxels, xs, ys, zs);
            this.floor = floor;
            this.solids = solids;
        }

        @Override
        public @Nullable BlockHitResult clip(Vec3 from, Vec3 to, BlockPos pos) {
            Vec3 delta = to.subtract(from);
            if (delta.lengthSqr() < EPS) return null;
            Vec3 origin = from.subtract(Vec3.atLowerCornerOf(pos)).add(0, floor, 0);
            double nearest = Double.POSITIVE_INFINITY;
            Vec3 hitNormal = null;
            for (List<Plane> solid : solids) {
                double enter = 0, leave = Math.min(1, nearest);
                Vec3 normal = null;
                for (Plane plane : solid) {
                    double distance = plane.distance - plane.normal.dot(origin);
                    double speed = plane.normal.dot(delta);
                    if (Math.abs(speed) < EPS) {
                        if (distance < -EPS) { leave = -1; break; }
                    } else if (speed < 0) {
                        double t = distance / speed;
                        if (t > enter) { enter = t; normal = plane.normal; }
                    } else {
                        leave = Math.min(leave, distance / speed);
                    }
                    if (enter > leave) break;
                }
                if (enter <= leave && enter < nearest) {
                    nearest = enter;
                    hitNormal = normal;
                }
            }
            if (!Double.isFinite(nearest)) return null;
            Vec3 normal = hitNormal == null ? delta.reverse() : hitNormal;
            Direction face = Direction.getNearest(normal.x, normal.y, normal.z);
            return new BlockHitResult(from.add(delta.scale(nearest)), face, pos, hitNormal == null);
        }
    }
}
