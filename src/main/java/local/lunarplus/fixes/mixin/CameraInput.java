package local.lunarplus.fixes.mixin;

import local.lunarplus.camera.FreeCamera;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = KeyboardInput.class, remap = false)
abstract class CameraInput extends ClientInput {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void plusOnly$movement(CallbackInfo ci) {
        if (!FreeCamera.active()) return;
        keyPresses = Input.EMPTY;
        moveVector = Vec2.ZERO;
        ci.cancel();
    }
}
