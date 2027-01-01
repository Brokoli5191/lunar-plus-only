package local.lunarplus.fixes.mixin;

import com.moonsworth.lunar.client.szqtukmelnhzeu.vcpaphjctnfutn;
import com.moonsworth.lunar.client.szqtukmelnhzeu.wlqmpowqqreyyo;
import java.util.function.Predicate;
import local.lunarplus.modules.OperatorSession;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Pseudo
@Mixin(targets = "com.moonsworth.lunar.client.szqtukmelnhzeu.nfqkzzifmvsonp.fieoblgxoyjelv.rqulbagwbedbcc", remap = false)
abstract class OperatorSpeclook {
    @ModifyArg(method = "<init>", index = 0, at = @At(value = "INVOKE",
            target = "Lcom/moonsworth/lunar/client/eqejaykhrtlfix/mhqmidaryaagqs/eifocywhylrcuy;vijhamzdhmrmtt(Ljava/util/function/Predicate;Ljava/lang/Object;)V"))
    private Predicate<String> plusOnly$world(Predicate<String> original) {
        return OperatorSession.worldSelection(original);
    }

    @Inject(method = "hhznldiezpptry()Z", at = @At("RETURN"), cancellable = true)
    private void plusOnly$operatorWorld(CallbackInfoReturnable<Boolean> result) {
        if (!result.getReturnValueZ() && OperatorSession.available()) result.setReturnValue(true);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void plusOnly$watch(CallbackInfo ci) {
        OperatorSession.listen(this::plusOnly$refresh);
    }

    @Unique
    private void plusOnly$refresh(String address, Boolean granted) {
        wlqmpowqqreyyo module = (wlqmpowqqreyyo)(Object)this;
        if (!granted) module.zgyqbnzsjsamjc(false);
        // Permissions may arrive after join. Ask Lunar to re-evaluate just this
        // card's existing local conditions without writing the user's toggle.
        var world = module.eabkrsiqksurjn(vcpaphjctnfutn.uheuncubqntmqi);
        var context = module.eabkrsiqksurjn(vcpaphjctnfutn.onrdfgeoeluain);
        if (world != null) world.jszfqhgngkmfds();
        if (context != null) context.twihkenczrdske(module, address);
        module.updateEnabled();
    }
}
