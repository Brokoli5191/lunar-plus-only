package local.lunarplus.fixes.mixin;

import com.moonsworth.lunar.client.bxsnzbdupcdlde.ivkaurthiagujx.nruqsjeekeasag.ooipbkmmecdeef.mqwzbdtubvimbh.sntxzgiiniuxed;
import com.moonsworth.lunar.client.muykmylajrcgzz.bliqayoonqoiaz;
import com.moonsworth.lunar.client.muykmylajrcgzz.kipwevwasurnyo;
import com.moonsworth.lunar.client.muykmylajrcgzz.emvevqbbdjxfxr.uczitbxybbdvxw.zjevyckdhimray.zzbiwhjhoetsyx;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Lunar 26.112 already dispatches lava events. Reuse its fog transforms, profile and enable checks. */
@Pseudo
@Mixin(targets = "com.moonsworth.lunar.client.szqtukmelnhzeu.nfqkzzifmvsonp.dqbagfpszzxphi.rvcbflfivcgxqe", remap = false)
abstract class LavaDensity {
    @Unique private bliqayoonqoiaz plusOnly$lava;

    @Inject(method = "uqiaequwuligdb", at = @At(value = "INVOKE", ordinal = 1,
        target = "Lcom/moonsworth/lunar/client/muykmylajrcgzz/emvevqbbdjxfxr/uczitbxybbdvxw/zjevyckdhimray$zzbiwhjhoetsyx;jqhuobovrtjnts([Lcom/moonsworth/lunar/client/muykmylajrcgzz/gzexorphvgcbmi;)Lcom/moonsworth/lunar/client/muykmylajrcgzz/emvevqbbdjxfxr/nbofhllkewtrlb/rflgftecykwsyo;"))
    private void plusOnly$addSlider(zzbiwhjhoetsyx section, CallbackInfo ci) {
        if (plusOnly$lava == null) {
            plusOnly$lava = kipwevwasurnyo.lzxdyrcyiepvqb("lavaFogDensity")
                    .idivknbtudcgwz("Lava Fog Density")
                    .cjnflymtxnygzm(0.5f).smqzettftuwndc(0.1f, 1.8f).zvzeihefyehshp();
        }
        section.jqhuobovrtjnts(plusOnly$lava);
    }

    @Inject(method = "mgirwmdmhwnxkn", at = @At("HEAD"), cancellable = true)
    private void plusOnly$lavaValue(sntxzgiiniuxed type, CallbackInfoReturnable<Float> cir) {
        if (type == sntxzgiiniuxed.LAVA && plusOnly$lava != null) {
            float value = plusOnly$lava.get();
            if (Float.isFinite(value)) cir.setReturnValue(Math.clamp(value, 0.1f, 1.8f));
        }
    }
}
