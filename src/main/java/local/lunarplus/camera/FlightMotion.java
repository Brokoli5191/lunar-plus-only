package local.lunarplus.camera;

/** Per-frame integration in game ticks. Movement is independent of player physics. */
public final class FlightMotion {
    public double x, y, z;
    public float yaw, pitch;
    private double vx, vy, vz;

    public FlightMotion(double x, double y, double z, float yaw, float pitch) {
        this.x = x; this.y = y; this.z = z;
        this.yaw = yaw; this.pitch = pitch;
    }

    public void turn(double dx, double dy) {
        yaw += (float) (dx * 0.15);
        pitch = Math.clamp((float) (pitch + dy * 0.15), -90f, 90f);
    }

    public void brake() { vx = vy = vz = 0; }

    public void step(double ticks, int forward, int left, int vertical, boolean fast,
                     boolean creative, float speed) {
        if (!Double.isFinite(ticks) || !Float.isFinite(speed) || ticks <= 0) return;
        ticks = Math.min(ticks, 2);
        double angle = Math.toRadians(yaw);
        double c = Math.cos(angle), s = Math.sin(angle);
        double scale = Math.clamp(speed, .1f, 4f);
        double horizontal = scale * (fast ? 2 : 1) * (creative ? .05 * .98 / .09 : .55);
        double rise = scale * (creative ? .15 / .4 : .55);
        if (forward != 0 && left != 0) horizontal /= Math.sqrt(2);
        double dx = (left * c - forward * s) * horizontal;
        double dz = (forward * c + left * s) * horizontal;
        double dy = vertical * rise;
        if (!creative) {
            brake();
            x += dx * ticks; y += dy * ticks; z += dz * ticks;
            return;
        }
        // Vanilla flying keeps 91% of horizontal and 60% of vertical velocity each tick.
        // Analytic integration gives the same displacement at 30 and 240 fps.
        double h = Math.pow(.91, ticks), v = Math.pow(.60, ticks);
        x += dx * ticks + (vx - dx) * (h - 1) / Math.log(.91);
        z += dz * ticks + (vz - dz) * (h - 1) / Math.log(.91);
        y += dy * ticks + (vy - dy) * (v - 1) / Math.log(.60);
        vx = dx + (vx - dx) * h; vy = dy + (vy - dy) * v; vz = dz + (vz - dz) * h;
    }
}
