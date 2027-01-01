package local.lunarplus.camera;

import local.lunarplus.modules.ExtraModules;
import net.minecraft.client.*;
import net.minecraft.client.player.LocalPlayer;

/** Detached view only. The real player remains in the world and keeps normal physics. */
public final class FreeCamera {
    private static FlightMotion motion;
    private static LocalPlayer owner;
    private static float health;
    private static int hurt;
    private FreeCamera() {}

    public static boolean active() { return motion != null; }

    public static void toggle() {
        var mc = Minecraft.getInstance();
        if (!mc.isSameThread()) {
            mc.execute(FreeCamera::toggle);
            return;
        }
        if (mc.gui.screen() != null || mc.gui.overlay() != null || !mc.isWindowActive()) return;
        if (active()) { stop(mc); return; }
        var p = mc.player;
        if (p == null || mc.level == null || p != mc.getCameraEntity() || !p.isAlive()
                || p.isSleeping() || p.isUsingItem() || !ExtraModules.cameraEnabled()) return;
        Camera camera = mc.gameRenderer.mainCamera();
        var pos = camera.position();
        motion = new FlightMotion(pos.x, pos.y, pos.z, camera.yRot(), camera.xRot());
        owner = p;
        health = p.getHealth() + p.getAbsorptionAmount();
        hurt = p.hurtTime;
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        mc.gameRenderer.checkEntityPostEffect(null);
    }

    private static void stop(Minecraft mc) {
        motion = null;
        owner = null;
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        mc.gameRenderer.checkEntityPostEffect(mc.getCameraEntity());
    }

    public static void check(Minecraft mc) {
        if (!active()) return;
        if (mc.player != owner || mc.level != owner.level() || mc.getCameraEntity() != owner
                || !owner.isAlive() || owner.isSleeping() || !ExtraModules.cameraEnabled()) {
            stop(mc);
            return;
        }
        float now = owner.getHealth() + owner.getAbsorptionAmount();
        if (ExtraModules.disableOnDamage() && (owner.hurtTime > hurt || now < health
                && owner.hurtTime > 0)) {
            stop(mc);
            return;
        }
        health = now;
        hurt = owner.hurtTime;
    }

    public static void damage(LocalPlayer player, float newHealth) {
        if (player == owner && active() && newHealth < player.getHealth() && ExtraModules.disableOnDamage())
            stop(Minecraft.getInstance());
    }

    public static void turn(double dx, double dy) {
        if (motion != null) motion.turn(dx, dy);
    }

    public static FlightMotion frame(Camera camera) {
        if (!active()) return null;
        var mc = Minecraft.getInstance();
        if (camera != mc.gameRenderer.mainCamera()) return null;
        check(mc);
        if (!active()) return null;
        var options = mc.options;
        if (options.getCameraType() != CameraType.THIRD_PERSON_BACK)
            options.setCameraType(CameraType.THIRD_PERSON_BACK);
        if (mc.isPaused() || !mc.isWindowActive() || mc.gui.screen() != null || mc.gui.overlay() != null) {
            motion.brake();
        } else {
            motion.step(mc.getDeltaTracker().getGameTimeDeltaTicks(),
                    axis(options.keyUp, options.keyDown), axis(options.keyLeft, options.keyRight),
                    axis(options.keyJump, options.keyShift), options.keySprint.isDown(),
                    ExtraModules.creative(), ExtraModules.speed());
        }
        return motion;
    }

    private static int axis(KeyMapping positive, KeyMapping negative) {
        return Boolean.compare(positive.isDown(), negative.isDown());
    }
}
