package local.lunarplus.fixes.mixin;

import local.lunarplus.sort.InventoryOrder;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractContainerScreen.class, remap = false)
abstract class InventorySort {
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void plusOnly$sort(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (event.button() == 2 && (Object)this instanceof InventoryScreen screen && InventoryOrder.sort(screen, event))
            cir.setReturnValue(true);
    }
}
