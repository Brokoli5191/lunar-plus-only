package local.lunarplus.fixes.mixin;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RecipeBookComponent.class, remap = false)
abstract class RecipePreview {
    @Shadow public abstract void fillGhostRecipe(RecipeDisplay display);

    @Redirect(method = "tryPlaceRecipe", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;handlePlaceRecipe(ILnet/minecraft/world/item/crafting/display/RecipeDisplayId;Z)V"))
    private void plusOnly$preview(MultiPlayerGameMode gameMode, int container, RecipeDisplayId id, boolean max,
                                  RecipeCollection collection, RecipeDisplayId selection, boolean shift) {
        if (id.index() >= 0) {
            gameMode.handlePlaceRecipe(container, id, max);
            return;
        }
        for (var entry : collection.getRecipes()) {
            if (entry.id().equals(id)) {
                fillGhostRecipe(entry.display());
                return;
            }
        }
    }

    @Inject(method = "recipeShown", at = @At("HEAD"), cancellable = true)
    private void plusOnly$noPreviewAcknowledgement(RecipeDisplayId id, CallbackInfo ci) {
        if (id.index() < 0) ci.cancel();
    }
}
