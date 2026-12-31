package probe;

import local.lunarplus.fixes.RecipeCatalog;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import java.util.List;

public final class RecipeProbe {
    public static void main(String[] args) {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var vanilla = ServerPacksSource.createVanillaPackSource().fullResources();
        try (var resources = new MultiPackResourceManager(PackType.SERVER_DATA, List.of(vanilla))) {
            var registries = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
            TagLoader.loadTagsForExistingRegistries(resources, registries).forEach(tags -> tags.apply());
        }
        var provider = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        var all = RecipeCatalog.load(provider, FeatureFlags.DEFAULT_FLAGS);
        System.out.println("Crafting previews: " + all.size());
        if (all.size() < 1200 || all.stream().anyMatch(x -> x.id().index() >= 0))
            throw new AssertionError("Unexpected vanilla catalog");
        var first = all.getFirst();
        var loadedAgain = RecipeCatalog.load(provider, FeatureFlags.DEFAULT_FLAGS);
        var second = loadedAgain.getFirst();
        var known = new RecipeDisplayEntry(new RecipeDisplayId(12), second.display(), second.group(),
                second.category(), second.craftingRequirements());
        var combined = RecipeCatalog.merge(List.of(known), all);
        if (combined.getFirst() != known || combined.contains(first)) throw new AssertionError("Duplicate recipe");
        long duplicates = RecipeCatalog.merge(loadedAgain, all).size() - all.size();
        if (duplicates > 0) throw new AssertionError("Duplicate previews: " + duplicates);
        System.out.println("PASS catalog, negative IDs and server precedence");
    }
}
