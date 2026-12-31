package local.lunarplus.fixes.mixin;

import local.lunarplus.fixes.ShieldFoil;
import org.spongepowered.asm.mixin.*;

@Pseudo
@Mixin(targets = "com.moonsworth.lunar.client.zbyormkebtwscz.pctwyrwcbbpreg.iuwrzvtzosljcy", remap = false)
abstract class FoilMarker implements ShieldFoil {
    @Unique private boolean plusOnly$shield;

    @Override public void plusOnly$markShield() { plusOnly$shield = true; }
    @Override public boolean plusOnly$isShield() { return plusOnly$shield; }
}
