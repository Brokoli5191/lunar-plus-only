package local.lunarplus.fixes.mixin;

import local.lunarplus.camera.FreeCamera;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LocalPlayer.class, remap = false)
abstract class CameraDamage {
    @Inject(method = "hurtTo", at = @At("HEAD"))
    private void plusOnly$hurt(float health, CallbackInfo ci) {
        FreeCamera.damage((LocalPlayer)(Object)this, health);
    }
}
