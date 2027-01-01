package local.lunarplus.fixes.mixin;

import local.lunarplus.camera.FreeCamera;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value = MouseHandler.class, remap = false)
abstract class CameraLook {
    @ModifyArgs(method = "turnPlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void plusOnly$look(Args delta) {
        if (FreeCamera.active()) {
            FreeCamera.turn(delta.get(0), delta.get(1));
            delta.set(0, 0d);
            delta.set(1, 0d);
        }
    }
}
