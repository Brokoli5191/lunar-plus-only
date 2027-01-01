package local.lunarplus.camera;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FlightMotionTest {
    @Test void defaultStopsAndNormalizes() {
        var m = new FlightMotion(7, 45, 80, 0, 0);
        m.step(1, 1, 1, 0, false, false, 1);
        assertEquals(.55, Math.hypot(m.x - 7, m.z - 80), 1e-8);
        double x = m.x, z = m.z;
        m.step(1, 0, 0, 0, false, false, 1);
        assertEquals(x, m.x);
        assertEquals(z, m.z);
        m.turn(600, 5000);
        assertEquals(90, m.pitch);
        m.step(1, 1, 0, -1, false, false, 1);
        assertEquals(x - .55, m.x, 1e-6);
        assertEquals(44.45, m.y, 1e-6);
    }

    @Test void creativeCoastsAndBrakes() {
        var m = new FlightMotion(0, 0, 0, 0, 0);
        m.step(1, 1, 0, 1, false, true, 1);
        double start = m.z;
        m.step(1, 0, 0, 0, false, true, 1);
        assertTrue(m.z > start);
        m.brake();
        double stop = m.z;
        m.step(1, 0, 0, 0, false, true, 1);
        assertEquals(stop, m.z);
    }

    @Test void independentOfFrameRate() {
        for (boolean creative : new boolean[]{true, false}) {
            var a = fly(30, creative);
            var b = fly(240, creative);
            assertEquals(a.x, b.x, 1e-8);
            assertEquals(a.y, b.y, 1e-8);
            assertEquals(a.z, b.z, 1e-8);
        }
    }

    private FlightMotion fly(int fps, boolean creative) {
        var m = new FlightMotion(0, 2, 0, 117, 0);
        for (int i = 0; i < fps; i++) m.step(20d / fps, 1, 1, 1, true, creative, 1.7f);
        return m;
    }
}
