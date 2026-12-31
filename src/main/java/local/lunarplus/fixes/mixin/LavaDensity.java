package local.lunarplus.fixes.mixin;

import com.moonsworth.lunar.client.szqtukmelnhzeu.rryjgwqvmdohei;
import local.lunarplus.fixes.LavaFog;
import com.moonsworth.lunar.client.muykmylajrcgzz.bliqayoonqoiaz;
import com.moonsworth.lunar.client.muykmylajrcgzz.kipwevwasurnyo;
import com.moonsworth.lunar.client.muykmylajrcgzz.emvevqbbdjxfxr.uczitbxybbdvxw.zjevyckdhimray.zzbiwhjhoetsyx;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Keep Lunar's own profile storage and the position directly below Water Fog Density. */
@Pseudo
@Mixin(targets = "com.moonsworth.lunar.client.szqtukmelnhzeu.nfqkzzifmvsonp.dqbagfpszzxphi.rvcbflfivcgxqe", remap = false)
abstract class LavaDensity implements LavaFog.Setting {
    @Unique private bliqayoonqoiaz plusOnly$lava;
    @Shadow private boolean qmxpsskevnnvlr() { throw new AssertionError(); }

    @Inject(method = "uqiaequwuligdb", at = @At(value = "INVOKE", ordinal = 1,
        target = "Lcom/moonsworth/lunar/client/muykmylajrcgzz/emvevqbbdjxfxr/uczitbxybbdvxw/zjevyckdhimray$zzbiwhjhoetsyx;jqhuobovrtjnts([Lcom/moonsworth/lunar/client/muykmylajrcgzz/gzexorphvgcbmi;)Lcom/moonsworth/lunar/client/muykmylajrcgzz/emvevqbbdjxfxr/nbofhllkewtrlb/rflgftecykwsyo;"))
    private void plusOnly$addSlider(zzbiwhjhoetsyx section, CallbackInfo ci) {
        if (plusOnly$lava == null) {
            plusOnly$lava = kipwevwasurnyo.lzxdyrcyiepvqb("lavaFogDensity")
                    .idivknbtudcgwz("Lava Fog Density")
                    .cjnflymtxnygzm(0.5f).smqzettftuwndc(0.0f, 1.8f).zvzeihefyehshp();
        }
        section.jqhuobovrtjnts(plusOnly$lava);
        LavaFog.bind(this);
    }

    @Override public float plusOnly$lavaValue() {
        if (plusOnly$lava == null || !((rryjgwqvmdohei)(Object)this).isEnabled()
                || !qmxpsskevnnvlr()) return 1f;
        Float value = plusOnly$lava.get();
        return value == null ? 1f : value;
    }
}
