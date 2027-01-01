package local.lunarplus.fixes.mixin;

import local.lunarplus.camera.FreeCamera;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value = Minecraft.class, remap = false)
abstract class CameraControls {
    @Inject(method = "tick", at = @At("HEAD"))
    private void plusOnly$check(CallbackInfo ci) {
        FreeCamera.check((Minecraft)(Object)this);
    }

    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void plusOnly$consume(CallbackInfo ci) {
        if (!FreeCamera.active()) return;
        var keys = ((Minecraft)(Object)this).options;
        while (keys.keyTogglePerspective.consumeClick()) {}
        while (keys.keyAttack.consumeClick()) {}
        while (keys.keyUse.consumeClick()) {}
        while (keys.keyPickItem.consumeClick()) {}
    }

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void plusOnly$attack(CallbackInfoReturnable<Boolean> cir) {
        if (FreeCamera.active()) cir.setReturnValue(false);
    }

    @Inject(method = {"startUseItem", "pickBlockOrEntity"}, at = @At("HEAD"), cancellable = true)
    private void plusOnly$block(CallbackInfo ci) {
        if (FreeCamera.active()) ci.cancel();
    }

    @ModifyVariable(method = "continueAttack", at = @At("HEAD"), argsOnly = true)
    private boolean plusOnly$mine(boolean holding) {
        return holding && !FreeCamera.active();
    }
}
