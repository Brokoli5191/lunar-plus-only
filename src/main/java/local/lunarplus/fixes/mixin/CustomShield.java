package local.lunarplus.fixes.mixin;

import com.moonsworth.lunar.client.ssmpdelqclmntm.sqjflpppibolpu.znkhewomfyfuty;
import com.moonsworth.lunar.client.zbyormkebtwscz.pctwyrwcbbpreg.iuwrzvtzosljcy;
import local.lunarplus.fixes.ShieldFoil;
import com.moonsworth.lunar.client.zbyormkebtwscz.axrnkbodlkzecz.awzamgqspabtjb.ojyhjmmlkzlmkw;
import com.moonsworth.lunar.client.zbyormkebtwscz.iaumtmsblkewhp.ikfbwltpmehfgn;
import com.moonsworth.lunar.dqzijtbjmcqnnv.ghqtkprcdbowtf.lhtzhgtbztruor.fvyojgjkfsilnd;
import com.moonsworth.lunar.dqzijtbjmcqnnv.kqsgbmqrcnszsl.mljnklabgciqvy.drtxtfpvhofzco;
import com.moonsworth.lunar.dqzijtbjmcqnnv.kqsgbmqrcnszsl.tlvrtqfpxbycdb.aqcpomurybsblm.upqgnflyzdcxvp.hntxjibqojzetv;
import com.moonsworth.lunar.dqzijtbjmcqnnv.kqsgbmqrcnszsl.tlvrtqfpxbycdb.rzjzcdjpafdrlo.hkpalwozoedkyu.fdmepplwzpevoi;
import com.moonsworth.lunar.dqzijtbjmcqnnv.kqsgbmqrcnszsl.xumrekskailtal.gajihljuhutnjb;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

/** Mark ONLY the fresh enchantment descriptor attached to a Lunar shield. The model may be shared. */
@Pseudo
@Mixin(targets = "com.moonsworth.lunar.client.zbyormkebtwscz.pctwyrwcbbpreg.hltwtutvxkhjxp", remap = false)
abstract class CustomShield {
    @Redirect(method = "eteexculzlxjhh", at = @At(value = "INVOKE",
        target = "Lcom/moonsworth/lunar/client/ssmpdelqclmntm/sqjflpppibolpu/znkhewomfyfuty;nnenanmnfkhsty("
            + "Lcom/moonsworth/lunar/client/zbyormkebtwscz/pctwyrwcbbpreg/iuwrzvtzosljcy;)"
            + "Lcom/moonsworth/lunar/client/ssmpdelqclmntm/sqjflpppibolpu/znkhewomfyfuty;"))
    private static znkhewomfyfuty plusOnly$flagShield(znkhewomfyfuty material, iuwrzvtzosljcy foil,
            drtxtfpvhofzco actor, hntxjibqojzetv owner, gajihljuhutnjb context, ikfbwltpmehfgn equipment,
            ojyhjmmlkzlmkw model, fdmepplwzpevoi state, fvyojgjkfsilnd view,
            boolean flag, boolean mirror, float tick, boolean preview) {
        if (model.zoijzjlwiirtlf() && (Object) foil instanceof ShieldFoil marker) {
            marker.plusOnly$markShield();
        }
        return material.nnenanmnfkhsty(foil);
    }
}
