package local.lunarplus.fixes.mixin;

import local.lunarplus.fixes.GlintTextures;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TextureManager.class, remap = false)
abstract class TextureCleanup {
    @Inject(method = "release", at = @At("HEAD"))
    private void plusOnly$invalidate(Identifier texture, CallbackInfo ci) {
        GlintTextures.invalidate(texture);
    }

    @Inject(method = "reload", at = @At("HEAD"))
    private void plusOnly$reload(CallbackInfoReturnable<?> cir) {
        GlintTextures.invalidate();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void plusOnly$close(CallbackInfo ci) {
        GlintTextures.close();
    }
}
