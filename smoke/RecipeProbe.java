package probe;

import local.lunarplus.fixes.RecipeCatalog;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.resources.Identifier;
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
import java.util.Map;

public final class RecipeProbe {
    public static void main(String[] args) throws ReflectiveOperationException, java.io.IOException {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        checkShieldMaterial();
        local.lunarplus.fixes.GlintProbe.verify();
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

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        var f = owner.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(owner);
    }

    private static void checkShieldMaterial() throws ReflectiveOperationException {
        var id = Identifier.fromNamespaceAndPath("lunar", "probe/shield.png");
        var type = local.lunarplus.fixes.ShieldMaterial.forTexture(id);
        if (type == null || type == RenderTypes.itemCutoutGlint(id) ||
                type != local.lunarplus.fixes.ShieldMaterial.forTexture(id) ||
                type.format() != RenderTypes.armorCutoutNoCullGlint(id).format())
            throw new AssertionError("Invalid shield material or vertex format");
        var setup = field(type, "state");
        if (field(setup, "textureTransform") != TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING)
            throw new AssertionError("Wrong glint transform");
        var textures = (Map<?, ?>) field(setup, "textures");
        if (!id.equals(field(textures.get("Sampler0"), "location")) ||
                !ItemFeatureRenderer.ENCHANTED_GLINT_ARMOR.equals(field(textures.get("GlintSampler"), "location")))
            throw new AssertionError("Missing shield or armor texture");
        Object pipeline;
        try {
            pipeline = field(type, "nonOitPipeline"); // 26.4
        } catch (NoSuchFieldException older) {
            pipeline = field(setup, "pipeline"); // 26.3
        }
        var defines = (ShaderDefines) pipeline.getClass().getMethod("getShaderDefines").invoke(pipeline);
        if (!defines.flags().contains("GLINT") || !(Float.parseFloat(defines.values().get("ALPHA_CUTOUT")) > 0))
            throw new AssertionError("No glint or alpha test");
        if (!Boolean.TRUE.equals(pipeline.getClass().getMethod("isCull").invoke(pipeline)))
            throw new AssertionError("Shield backfaces would still render");
        if (field(setup, "layeringTransform") != net.minecraft.client.renderer.rendertype.LayeringTransform.NO_LAYERING)
            throw new AssertionError("Unexpected armor depth offset on shield");
        System.out.println("PASS culled shield, no depth offset, armor animation, glint and alpha cutout");
    }
}
