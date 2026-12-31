package local.lunarplus.style.mixin;

import com.google.protobuf.RpcCallback;
import com.google.protobuf.RpcController;
import com.lunarclient.websocket.cosmetic.v2.CosmeticService;
import com.lunarclient.websocket.cosmetic.v2.LoginResponse;
import com.lunarclient.websocket.cosmetic.v2.UpdateLogoColorRequest;
import com.lunarclient.websocket.cosmetic.v2.UpdateLogoColorResponse;
import com.lunarclient.websocket.cosmetic.v2.UpdateLunarPlusColorRequest;
import com.lunarclient.websocket.cosmetic.v2.UpdateLunarPlusColorResponse;
import com.lunarclient.websocket.cosmetic.v2.UpdateOutfitRequest;
import com.lunarclient.websocket.cosmetic.v2.UpdateOutfitResponse;
import local.lunarplus.Preferences;
import local.lunarplus.style.LocalPlus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep Lunar's original wardrobe service. Only the two color calls are consumed locally. */
@Mixin(value = CosmeticService.Stub.class, remap = false)
public abstract class CosmeticColors {
    @ModifyVariable(method = "login", at = @At("HEAD"), argsOnly = true, index = 3)
    private RpcCallback<LoginResponse> plusOnly$onWardrobe(RpcCallback<LoginResponse> callback) {
        return LocalPlus.wrap(callback);
    }

    @ModifyVariable(method = "updateOutfit", at = @At("HEAD"), argsOnly = true, index = 2)
    private UpdateOutfitRequest plusOnly$saveOutfit(UpdateOutfitRequest request) {
        return LocalPlus.outgoing(request);
    }

    @ModifyVariable(method = "updateOutfit", at = @At("HEAD"), argsOnly = true, index = 3)
    private RpcCallback<UpdateOutfitResponse> plusOnly$showSavedOutfit(RpcCallback<UpdateOutfitResponse> callback) {
        return LocalPlus.afterSave(callback);
    }

    @Inject(method = "updateLunarPlusColor", at = @At("HEAD"), cancellable = true)
    private void plusOnly$plus(RpcController controller, UpdateLunarPlusColorRequest request,
                              RpcCallback<UpdateLunarPlusColorResponse> callback, CallbackInfo call) {
        call.cancel();
        Preferences.LOCAL.plus(request.getPlusColor().getColor(), request.getPlusHidden());
        if (callback != null) callback.run(UpdateLunarPlusColorResponse.getDefaultInstance());
    }

    @Inject(method = "updateLogoColor", at = @At("HEAD"), cancellable = true)
    private void plusOnly$logo(RpcController controller, UpdateLogoColorRequest request,
                              RpcCallback<UpdateLogoColorResponse> callback, CallbackInfo call) {
        call.cancel();
        Preferences.LOCAL.logo(request.hasLogoColor() ? request.getLogoColor().getColor() : -1);
        if (callback != null) callback.run(UpdateLogoColorResponse.newBuilder()
                .setStatus(UpdateLogoColorResponse.Status.STATUS_OK)
                .setLogoColor(request.getLogoColor()).build());
    }
}
