package local.lunarplus.fixes;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.display.*;

/** Negative IDs are reserved for local previews and never go to the server. */
public final class RecipeCatalog {
    private RecipeCatalog() {}

    public static List<RecipeDisplayEntry> load(HolderLookup.Provider registries, FeatureFlagSet features) {
        var ops = registries.createSerializationContext(JsonOps.INSTANCE);
        var results = new ArrayList<RecipeDisplayEntry>();
        var groups = new HashMap<String, Integer>();
        int skipped = 0;
        var pack = ServerPacksSource.createVanillaPackSource().fullResources();
        try (var resources = new MultiPackResourceManager(PackType.SERVER_DATA, List.of(pack))) {
            var files = FileToIdConverter.registry(Registries.RECIPE).listMatchingResources(resources);
            for (var file : new TreeMap<>(files).values()) {
                try (var reader = file.openAsReader()) {
                    var json = JsonParser.parseReader(reader).getAsJsonObject();
                    if (!json.get("type").getAsString().startsWith("minecraft:crafting_")) continue;
                    var decoded = Recipe.DIRECT_CODEC.parse(ops, json).result().orElse(null);
                    if (!(decoded instanceof CraftingRecipe recipe) || recipe.isSpecial()
                            || recipe.placementInfo().isImpossibleToPlace()) continue;
                    var group = recipe.group().isEmpty() ? OptionalInt.empty()
                            : OptionalInt.of(groups.computeIfAbsent(recipe.group(), k -> -1 - groups.size()));
                    for (var display : recipe.display()) {
                        if (display.isEnabled(features)) {
                            results.add(new RecipeDisplayEntry(new RecipeDisplayId(-1 - results.size()), display,
                                    group, recipe.recipeBookCategory(), Optional.of(recipe.placementInfo().ingredients())));
                        }
                    }
                } catch (IOException | RuntimeException unsupported) {
                    skipped++;
                }
            }
        }
        if (skipped > 0) System.err.println("[Lunar Plus Only] Skipped " + skipped + " incompatible recipe files");
        return List.copyOf(results);
    }

    public static List<RecipeDisplayEntry> merge(Iterable<RecipeDisplayEntry> known, List<RecipeDisplayEntry> local) {
        var merged = new ArrayList<RecipeDisplayEntry>();
        var seen = new HashSet<RecipeDisplay>();
        for (var entry : known) {
            merged.add(entry);
            seen.add(entry.display());
        }
        for (var preview : local) {
            if (seen.add(preview.display())) merged.add(preview);
        }
        return merged;
    }
}
