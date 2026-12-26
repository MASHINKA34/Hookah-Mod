package com.hookahmod.client;

/** The shared visual effects edit these values before vanilla renders the frame. */
public abstract class ViewportEvent {
    private final double partialTick;

    private ViewportEvent(double partialTick) { this.partialTick = partialTick; }
    public double getPartialTick() { return partialTick; }

    public static final class ComputeFov extends ViewportEvent {
        private double fov;

        public ComputeFov(double partialTick, double fov) {
            super(partialTick);
            this.fov = fov;
        }

        public double getFOV() { return fov; }
        public void setFOV(double value) { fov = value; }
    }

    public static final class ComputeCameraAngles extends ViewportEvent {
        private float yaw;
        private float pitch;
        private float roll;

        public ComputeCameraAngles(double partialTick, float yaw, float pitch, float roll) {
            super(partialTick);
            this.yaw = yaw;
            this.pitch = pitch;
            this.roll = roll;
        }

        public float getYaw() { return yaw; }
        public void setYaw(float value) { yaw = value; }
        public float getPitch() { return pitch; }
        public void setPitch(float value) { pitch = value; }
        public float getRoll() { return roll; }
        public void setRoll(float value) { roll = value; }
    }

    public static final class ComputeFogColor extends ViewportEvent {
        private float red;
        private float green;
        private float blue;

        public ComputeFogColor(double partialTick, float red, float green, float blue) {
            super(partialTick);
            this.red = red;
            this.green = green;
            this.blue = blue;
        }

        public float getRed() { return red; }
        public void setRed(float value) { red = value; }
        public float getGreen() { return green; }
        public void setGreen(float value) { green = value; }
        public float getBlue() { return blue; }
        public void setBlue(float value) { blue = value; }
    }
}
