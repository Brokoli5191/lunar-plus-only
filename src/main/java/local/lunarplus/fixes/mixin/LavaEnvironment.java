package local.lunarplus.fixes.mixin;

import local.lunarplus.fixes.LavaFog;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.LavaFogEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LavaFogEnvironment.class, remap = false)
abstract class LavaEnvironment {
    @Inject(method = "setupFog", at = @At("RETURN"))
    private void plusOnly$applyLavaDensity(FogData fog, Camera camera, ClientLevel level, float renderDistance,
                                            DeltaTracker timer, CallbackInfo ci) {
        LavaFog.adjust(fog, renderDistance);
    }
}
