package local.lunarplus.fixes.mixin;

import com.moonsworth.lunar.client.szqtukmelnhzeu.wlqmpowqqreyyo;
import local.lunarplus.modules.ExtraModules;
import java.util.Map;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.moonsworth.lunar.client.fezrnkshcocqyz.ptqluowbnpxkso.ymcojylhbgyccw", remap = false)
abstract class ModuleList {
    @Inject(method = "suvijuiyuaaqsp()Ljava/util/Map;", at = @At("RETURN"))
    private void plusOnly$register(CallbackInfoReturnable<Map<Class<? extends wlqmpowqqreyyo>, wlqmpowqqreyyo>> result) {
        ExtraModules.register(result.getReturnValue());
    }
}
