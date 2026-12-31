package local.lunarplus.fixes.mixin;

import java.util.ArrayList;
import java.util.List;
import local.lunarplus.fixes.GlintTextures;
import net.minecraft.client.renderer.rendertype.PreparedRenderType.Texture;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RenderSetup.class, remap = false)
abstract class EquipmentGlint {
    @Shadow @Final private TextureTransform textureTransform;

    @Inject(method = "prepareTextures", at = @At("RETURN"), cancellable = true)
    private void plusOnly$color(CallbackInfoReturnable<List<Texture>> cir) {
        boolean armor = textureTransform == TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING;
        if (!armor && textureTransform != TextureTransform.ENTITY_GLINT_TEXTURING) return;
        List<Texture> original = cir.getReturnValue();
        // Patterned shields and trimmed armor have a separate, single-sampler pass.
        int index = GlintTextures.layer(original);
        if (index < 0) return;
        Texture layer = original.get(index);
        Texture tinted = GlintTextures.tint(layer, armor);
        if (tinted != layer) {
            List<Texture> result = new ArrayList<>(original);
            result.set(index, tinted);
            cir.setReturnValue(result);
        }
    }
}
