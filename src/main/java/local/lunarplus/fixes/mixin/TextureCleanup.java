package local.lunarplus.fixes.mixin;

import local.lunarplus.fixes.GlintTextures;
import net.minecraft.client.renderer.texture.TextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TextureManager.class, remap = false)
abstract class TextureCleanup {
    @Inject(method = "close", at = @At("HEAD"))
    private void plusOnly$close(CallbackInfo ci) {
        GlintTextures.close();
    }
}
