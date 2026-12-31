package local.lunarplus.fixes;

import net.minecraft.client.renderer.fog.FogData;

/** Controls the lava environment only. The normal view-distance fog remains in effect. */
public final class LavaFog {
    @FunctionalInterface
    public interface Setting {
        float plusOnly$lavaValue();
    }

    private static volatile Setting setting;
    private LavaFog() {}

    public static void bind(Setting current) {
        setting = current;
    }

    public static void adjust(FogData fog, float renderDistance) {
        var option = setting;
        if (option == null || fog.environmentalStart < 0f) return; // vanilla spectator range
        float raw = option.plusOnly$lavaValue();
        if (!Float.isFinite(raw)) return;
        // Match the hundredths displayed by Lunar, including a slider that rounds to 0.00.
        float density = Math.round(Math.clamp(raw, 0f, 1.8f) * 100f) / 100f;
        if (density == 1f) return;
        if (density == 0f) {
            // Keep a finite nonzero span for shaders. Visibility stays clear up to the view limit.
            fog.environmentalStart = Math.max(16f, renderDistance) + 16f;
            fog.environmentalEnd = fog.environmentalStart + 16f;
        } else {
            // Lower density extends the real vanilla range, including the fire resistance bonus.
            fog.environmentalStart /= density;
            fog.environmentalEnd /= density;
        }
        fog.skyEnd = fog.environmentalEnd;
        fog.cloudEnd = fog.environmentalEnd;
    }
}
