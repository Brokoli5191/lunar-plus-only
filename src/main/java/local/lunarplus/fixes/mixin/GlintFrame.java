package local.lunarplus.fixes.mixin;

import local.lunarplus.fixes.GlintTextures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Before renderLevel, renderItemInHand and the GUI open their render passes. */
@Mixin(value = GameRenderer.class, remap = false)
abstract class GlintFrame {
    @Inject(method = "render()V", at = @At("HEAD"))
    private void plusOnly$preload(CallbackInfo ci) {
        GlintTextures.beginFrame(Minecraft.getInstance());
    }
}
