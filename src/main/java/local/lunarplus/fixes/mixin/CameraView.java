package local.lunarplus.fixes.mixin;

import local.lunarplus.camera.FreeCamera;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Camera.class, remap = false)
abstract class CameraView {
    @Shadow private boolean detached;
    @Shadow protected abstract void setRotation(float yaw, float pitch);
    @Shadow protected abstract void setPosition(double x, double y, double z);

    // Override the pose only. Vanilla still evaluates fog, frustum and the environment at this position.
    @Inject(method = "alignWithEntity", at = @At("HEAD"), cancellable = true)
    private void plusOnly$pose(float partial, CallbackInfo ci) {
        var view = FreeCamera.frame((Camera)(Object)this);
        if (view == null) return;
        detached = true;
        setRotation(view.yaw, view.pitch);
        setPosition(view.x, view.y, view.z);
        ci.cancel();
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void plusOnly$insideBlock(CameraRenderState state, DeltaTracker time, CallbackInfo ci) {
        if (!FreeCamera.active()) return;
        var client = Minecraft.getInstance();
        if ((Object)this == client.gameRenderer.mainCamera() && client.level != null
                && client.level.getBlockState(state.blockPos).isSolidRender()) state.smartCull = false;
    }
}
