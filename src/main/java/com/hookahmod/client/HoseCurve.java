package com.hookahmod.client;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Centerline in hookah model space, with fixed attachments at the socket and the hand. */
record HoseCurve(Vec3 start, Vec3 lead, Vec3 approach, Vec3 end, Vec3 deflection, SocketBend bend, SocketBend inlet) {
    static final Vec3 PORT = new Vec3(4.25 / 16, 15.5 / 16, 0.5);
    static final Vec3 WEST = new Vec3(-1, 0, 0);
    static final Vec3 DOWN = new Vec3(0, -1, 0);
    private static final double BEND_PORTION = 0.25;
    // Blockbench rotates the west-facing hose -17.5 degrees about Z.
    private static final double MOUNT_COS = Math.cos(Math.toRadians(17.5));
    private static final double MOUNT_SIN = Math.sin(Math.toRadians(17.5));

    HoseCurve(Vec3 start, Vec3 lead, Vec3 approach, Vec3 end, Vec3 deflection) {
        this(start, lead, approach, end, deflection, null, null);
    }

    static HoseCurve hanging(Vec3 start, Vec3 outward) {
        return new HoseCurve(start, start.add(mountedOffset(outward, 0.40, -0.14)),
                start.add(mountedOffset(outward, 0.48, -0.62)), start.add(mountedOffset(outward, 0.57, -0.90)), Vec3.ZERO);
    }

    private static Vec3 mountedOffset(Vec3 outward, double reach, double height) {
        return outward.scale(reach * MOUNT_COS - height * MOUNT_SIN).add(0, reach * MOUNT_SIN + height * MOUNT_COS, 0);
    }

    static HoseCurve held(Vec3 start, Vec3 outward, Vec3 end, Vec3 down, Vec3 lag,
                          double maxRange, double unitsPerBlock) {
        return held(start, outward, end, down, lag, maxRange, unitsPerBlock, null);
    }

    static HoseCurve held(Vec3 start, Vec3 outward, Vec3 end, Vec3 down, Vec3 lag,
                          double maxRange, double unitsPerBlock, Vec3 inletDirection) {
        Vec3 pull = end.subtract(start).normalize();
        double distance = start.distanceTo(end) / unitsPerBlock;
        double slack = Mth.clamp(1.0 - distance / Math.max(1.0, maxRange), 0.0, 1.0);
        double sag = Math.sqrt(slack) * Math.min(0.72, 0.18 + distance * 0.29);
        double reverse = Math.max(0, -outward.dot(pull));
        // Guide a hose pulled across the hookah around one side of the connector.
        Vec3 aim = pull.add(down.scale(0.36)).add(outward.cross(DOWN).scale(0.48 * reverse * reverse)).normalize();
        Vec3 direction = mountedOffset(outward, 0.40, -0.14).normalize();
        SocketBend bend = SocketBend.turn(start, direction, aim, 0.29, 0.12);
        Vec3 join = bend.exit;
        SocketBend inlet = inletDirection == null ? null : SocketBend.turn(end, inletDirection,
                join.subtract(end).normalize().add(down.scale(0.35)).normalize(), 0.18 * unitsPerBlock, 0.07 * unitsPerBlock);
        Vec3 last = inlet == null ? end : inlet.exit;
        double reach = join.distanceTo(last);
        double handle = Math.min(Math.max(0.15, reach * 0.27), 0.34 + 0.55 * Math.sqrt(reach));
        Vec3 lead = join.add(bend.heading.scale(handle));
        Vec3 approach = inlet == null ? end.lerp(join, 0.26).add(down.scale(0.16 * slack * unitsPerBlock))
                : last.add(inlet.heading.scale(handle));
        return new HoseCurve(start, lead, approach, end, down.scale(sag * unitsPerBlock).add(lag.scale(slack)), bend, inlet);
    }

    double estimatedLength() {
        Vec3 join = bend == null ? start : bend.exit;
        Vec3 last = inlet == null ? end : inlet.exit;
        return (bend == null ? 0 : bend.length) + (inlet == null ? 0 : inlet.length)
                + join.distanceTo(lead) + lead.distanceTo(approach) + approach.distanceTo(last) + 2.0 * deflection.length();
    }

    Vec3 point(double t) {
        double lo = bend == null ? 0 : BEND_PORTION;
        double hi = inlet == null ? 1 : 1 - BEND_PORTION;
        if (bend != null && t <= lo) return bend.point(start, t / lo);
        if (inlet != null && t >= hi) return inlet.point(end, (1.0 - t) / BEND_PORTION);
        Vec3 join = bend == null ? start : bend.exit;
        Vec3 last = inlet == null ? end : inlet.exit;
        t = (t - lo) / (hi - lo);
        double u = 1.0 - t;
        // A bell with zero slope at each end preserves the socket angle and the hand attachment.
        double bell = 16.0 * t * t * u * u;
        return join.scale(u * u * u).add(lead.scale(3.0 * u * u * t))
                .add(approach.scale(3.0 * u * t * t)).add(last.scale(t * t * t))
                .add(deflection.scale(bell));
    }

    /** Fixed-radius elbow prevents a tightly stretched hose folding back through its own socket. */
    record SocketBend(Vec3 direction, Vec3 plane, Vec3 heading, Vec3 exit, double length, double radius, double straight) {
        static SocketBend turn(Vec3 start, Vec3 direction, Vec3 aim, double radius, double straight) {
            double dot = Mth.clamp(direction.dot(aim), -1.0, 1.0);
            Vec3 plane = aim.subtract(direction.scale(dot));
            if (plane.lengthSqr() < 1.0E-8) {
                Vec3 reference = Math.abs(direction.y) < 0.9 ? DOWN : WEST;
                plane = reference.subtract(direction.scale(reference.dot(direction)));
            }
            plane = plane.normalize();
            double angle = Math.acos(dot);
            Vec3 exit = atAngle(start, direction, plane, angle, radius, straight);
            return new SocketBend(direction, plane, aim, exit, straight + radius * angle, radius, straight);
        }

        Vec3 point(Vec3 start, double t) {
            double distance = length * t;
            if (distance <= straight) return start.add(direction.scale(distance));
            return atAngle(start, direction, plane, (distance - straight) / radius, radius, straight);
        }

        private static Vec3 atAngle(Vec3 start, Vec3 direction, Vec3 plane, double angle, double radius, double straight) {
            return start.add(direction.scale(straight + radius * Math.sin(angle)))
                    .add(plane.scale(radius * (1.0 - Math.cos(angle))));
        }
    }
}
