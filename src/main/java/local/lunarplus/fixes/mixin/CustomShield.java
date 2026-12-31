package local.lunarplus.fixes.mixin;

import com.moonsworth.lunar.client.util.ckbbnprdslrehi;
import com.moonsworth.lunar.client.zbyormkebtwscz.axrnkbodlkzecz.awzamgqspabtjb.ojyhjmmlkzlmkw;
import com.moonsworth.lunar.client.zbyormkebtwscz.iaumtmsblkewhp.ikfbwltpmehfgn;
import com.moonsworth.lunar.dqzijtbjmcqnnv.ghqtkprcdbowtf.lhtzhgtbztruor.fvyojgjkfsilnd;
import com.moonsworth.lunar.dqzijtbjmcqnnv.kqsgbmqrcnszsl.mljnklabgciqvy.drtxtfpvhofzco;
import com.moonsworth.lunar.dqzijtbjmcqnnv.kqsgbmqrcnszsl.tlvrtqfpxbycdb.aqcpomurybsblm.upqgnflyzdcxvp.hntxjibqojzetv;
import com.moonsworth.lunar.dqzijtbjmcqnnv.kqsgbmqrcnszsl.tlvrtqfpxbycdb.rzjzcdjpafdrlo.hkpalwozoedkyu.fdmepplwzpevoi;
import com.moonsworth.lunar.dqzijtbjmcqnnv.kqsgbmqrcnszsl.tlvrtqfpxbycdb.rzjzcdjpafdrlo.hkpalwozoedkyu.fdmepplwzpevoi.snhtkbllhfhrkc;
import com.moonsworth.lunar.dqzijtbjmcqnnv.kqsgbmqrcnszsl.xumrekskailtal.gajihljuhutnjb;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

/** Lunar's extra foil layer ignores the alpha cutouts of custom shield models. */
@Pseudo
@Mixin(targets = "com.moonsworth.lunar.client.zbyormkebtwscz.pctwyrwcbbpreg.hltwtutvxkhjxp", remap = false)
abstract class CustomShield {
    @Redirect(method = "eteexculzlxjhh", at = @At(value = "INVOKE",
        target = "Lcom/moonsworth/lunar/client/util/ckbbnprdslrehi;vjgumuexuggvkz(Lcom/moonsworth/lunar/dqzijtbjmcqnnv/kqsgbmqrcnszsl/tlvrtqfpxbycdb/rzjzcdjpafdrlo/hkpalwozoedkyu/fdmepplwzpevoi;)Lcom/moonsworth/lunar/dqzijtbjmcqnnv/kqsgbmqrcnszsl/tlvrtqfpxbycdb/rzjzcdjpafdrlo/hkpalwozoedkyu/fdmepplwzpevoi$snhtkbllhfhrkc;"))
    private static snhtkbllhfhrkc plusOnly$foil(fdmepplwzpevoi item, drtxtfpvhofzco actor,
            hntxjibqojzetv owner, gajihljuhutnjb context, ikfbwltpmehfgn equipment,
            ojyhjmmlkzlmkw model, fdmepplwzpevoi state, fvyojgjkfsilnd view,
            boolean flag, boolean mirror, float tick, boolean preview) {
        return model.zoijzjlwiirtlf() ? snhtkbllhfhrkc.NONE : ckbbnprdslrehi.vjgumuexuggvkz(item);
    }
}
