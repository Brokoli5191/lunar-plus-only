package local.lunarplus.fixes.mixin;

import com.moonsworth.lunar.client.zbyormkebtwscz.jlwjtrrmspauos.owghpajxrqcnbg.jdohhdhopzjyph.ljopaihualioln;
import com.moonsworth.lunar.dqzijtbjmcqnnv.kqsgbmqrcnszsl.tlvrtqfpxbycdb.rmlrjopgeicwcm;
import local.lunarplus.fixes.ShieldFoil;
import local.lunarplus.fixes.GlintTextures;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/** Use a single material that samples the shield alpha before shading the glint.
 * The separate outline and emissive calls in Lunar's renderer are deliberately untouched. */
@Pseudo
@Mixin(targets = "com.moonsworth.lunar.client.zbyormkebtwscz.pctwyrwcbbpreg.sbewvddcffqeum", remap = false)
abstract class ShieldRenderer {
    @ModifyArgs(method = "ldfpsiocxmjqcb", at = @At(value = "INVOKE",
        target = "Lcom/moonsworth/lunar/client/zbyormkebtwscz/pctwyrwcbbpreg/sbewvddcffqeum;iegfydsdzxuzwb("
            + "Lcom/moonsworth/lunar/client/zbyormkebtwscz/jlwjtrrmspauos/owghpajxrqcnbg/jdohhdhopzjyph$ljopaihualioln;"
            + "Lcom/moonsworth/lunar/dqzijtbjmcqnnv/kqsgbmqrcnszsl/tlvrtqfpxbycdb/povizmdrmipxwd;"
            + "Lcom/moonsworth/lunar/dqzijtbjmcqnnv/kqsgbmqrcnszsl/tlvrtqfpxbycdb/rmlrjopgeicwcm;IIZZ"
            + "Lcom/moonsworth/lunar/client/zbyormkebtwscz/pctwyrwcbbpreg/iuwrzvtzosljcy;)Z"))
    private static void plusOnly$combine(Args draw) {
        Object foil = draw.get(7);
        if (!(foil instanceof ShieldFoil marker) || !marker.plusOnly$isShield()) return;

        // Lunar can draw the mesh inside an already open render pass. Never let Minecraft
        // lazily load an additional texture there, even on first join or while packs reload.
        draw.set(7, null);
        if (!GlintTextures.shieldReady()) return;
        ljopaihualioln mesh = draw.get(0);
        var texture = mesh.tuljthgsidwuuw();
        if (texture == null) return;
        Identifier id = (Object) texture instanceof Identifier key ? key
                : Identifier.fromNamespaceAndPath(texture.bridge$getDomain(), texture.bridge$getPath());
        var combined = RenderTypes.armorCutoutNoCullGlint(id);
        if (combined instanceof rmlrjopgeicwcm lunarType) {
            draw.set(2, lunarType);
        }
    }
}
