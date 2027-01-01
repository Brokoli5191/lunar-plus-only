package local.lunarplus.fixes.mixin;

import local.lunarplus.modules.OperatorSession;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Minecraft.class, remap = false)
abstract class OperatorSessionTick {
    @Inject(method = "tick", at = @At("RETURN"))
    private void plusOnly$operatorSession(CallbackInfo ci) {
        OperatorSession.tick((Minecraft)(Object)this);
    }
}
