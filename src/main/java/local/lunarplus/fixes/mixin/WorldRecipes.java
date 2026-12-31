package local.lunarplus.fixes.mixin;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Session-only additions for the local owner. No changes to the saved book, advancements or LAN guests. */
@Mixin(value = ServerRecipeBook.class, remap = false)
abstract class WorldRecipes {
    @Shadow @Final protected Set<ResourceKey<Recipe<?>>> known;
    @Unique private Set<ResourceKey<Recipe<?>>> plusOnly$session = Set.of();

    @Inject(method = "sendInitialRecipeBook", at = @At("HEAD"))
    private void plusOnly$load(ServerPlayer player, CallbackInfo ci) {
        plusOnly$session = Set.of();
        var server = player.level().getServer();
        if (server == null || !server.isSingleplayerOwner(player.nameAndId())) return;
        var recipes = new HashSet<ResourceKey<Recipe<?>>>();
        for (var holder : server.getRecipeManager().getLearnableRecipes()) {
            if (holder.value() instanceof CraftingRecipe) recipes.add(holder.id());
        }
        plusOnly$session = recipes;
    }

    @Redirect(method = "sendInitialRecipeBook", at = @At(value = "FIELD", ordinal = 1,
        target = "Lnet/minecraft/stats/ServerRecipeBook;known:Ljava/util/Set;"))
    private Set<ResourceKey<Recipe<?>>> plusOnly$display(ServerRecipeBook book) {
        if (plusOnly$session.isEmpty()) return known;
        var combined = new HashSet<>(known);
        combined.addAll(plusOnly$session);
        return combined;
    }

    @Inject(method = "contains", at = @At("HEAD"), cancellable = true)
    private void plusOnly$allowPlacement(ResourceKey<Recipe<?>> key, CallbackInfoReturnable<Boolean> cir) {
        if (key != null && plusOnly$session.contains(key)) cir.setReturnValue(true);
    }
}
