package local.lunarplus.fixes.mixin;

import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import java.util.concurrent.ThreadPoolExecutor;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerSelectionList.class, remap = false)
abstract class ServerListWorkers {
    @Shadow @Final private static ThreadPoolExecutor THREAD_POOL;

    // Keep vanilla's scheduling, DNS, rate of submissions, and connection lifecycle.
    // Start additional workers only on demand. Leave other pool customizations alone.
    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void plusOnly$pingWorkers(CallbackInfo ci) {
        if (THREAD_POOL.getCorePoolSize() == 5 && THREAD_POOL.getMaximumPoolSize() >= 8
                && Runtime.getRuntime().availableProcessors() >= 4) {
            THREAD_POOL.setCorePoolSize(8);
        }
    }
}
