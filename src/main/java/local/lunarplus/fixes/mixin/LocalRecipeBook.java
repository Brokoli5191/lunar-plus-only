package local.lunarplus.fixes.mixin;

import java.util.List;
import local.lunarplus.fixes.RecipeCatalog;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientRecipeBook.class, remap = false)
abstract class LocalRecipeBook {
    @Unique private List<RecipeDisplayEntry> plusOnly$previews;

    @Inject(method = "clear", at = @At("HEAD"))
    private void plusOnly$invalidate(CallbackInfo ci) {
        plusOnly$previews = null;
    }

    @ModifyArg(method = "rebuildCollections", index = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/ClientRecipeBook;categorizeAndGroupRecipes(Ljava/lang/Iterable;)Ljava/util/Map;"))
    private Iterable<RecipeDisplayEntry> plusOnly$addMissing(Iterable<RecipeDisplayEntry> known) {
        var minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.level == null || minecraft.hasSingleplayerServer()) return known;
        if (plusOnly$previews == null) {
            try {
                plusOnly$previews = RecipeCatalog.load(minecraft.level.registryAccess(), minecraft.level.enabledFeatures());
            } catch (RuntimeException | LinkageError incompatible) {
                plusOnly$previews = List.of();
                System.err.println("[Lunar Plus Only] Cannot load local previews. Keeping the server recipe book.");
            }
        }
        return RecipeCatalog.merge(known, plusOnly$previews);
    }
}
