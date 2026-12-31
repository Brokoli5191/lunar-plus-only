package local.lunarplus.fixes;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.resources.Identifier;

/** Some Lunar shield models contain overlapping front and reversed faces.
 * A two-sided armor material draws both at equal depth. Use Minecraft's culled
 * item cutout pipeline with the existing armor sampler and animation instead. */
public final class ShieldMaterial {
    private static final ConcurrentHashMap<Identifier, RenderType> CACHE = new ConcurrentHashMap<>();
    private static volatile boolean unsupported;
    private ShieldMaterial() {}

    public static RenderType forTexture(Identifier id) {
        if (unsupported) return null;
        return CACHE.computeIfAbsent(id, ShieldMaterial::build);
    }

    private static RenderType build(Identifier id) {
        try {
            RenderType seed = RenderTypes.itemCutoutGlint(id);
            RenderSetup setup = builder(seed)
                    .withTexture("Sampler0", id)
                    .withTexture("GlintSampler", ItemFeatureRenderer.ENCHANTED_GLINT_ARMOR)
                    .setTextureTransform(TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING)
                    .useLightmap().useOverlay()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup();
            Method create = RenderType.class.getDeclaredMethod("create", String.class, RenderSetup.class);
            create.setAccessible(true);
            return (RenderType) create.invoke(null, "plus_only_shield_glint", setup);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException incompatible) {
            unsupported = true;
            System.err.println("[Lunar Plus Only] Keeping Lunar's original shield material: "
                    + incompatible.getClass().getSimpleName());
            return null;
        }
    }

    // The pipeline moved Java packages in 26.4. Resolve only on first use of each
    // texture. Never modify the shared vanilla type or change other items.
    private static RenderSetup.RenderSetupBuilder builder(RenderType seed) throws ReflectiveOperationException {
        Method factory;
        Object pipeline;
        Class<?> pipelineType;
        try {
            Field field = RenderType.class.getDeclaredField("nonOitPipeline");
            field.setAccessible(true);
            pipelineType = field.getType();
            pipeline = field.get(seed);
            factory = RenderSetup.class.getMethod("nonOitBuilder", pipelineType);
        } catch (NoSuchFieldException older) {
            Method get = RenderType.class.getMethod("pipeline");
            pipelineType = get.getReturnType();
            pipeline = get.invoke(seed);
            factory = RenderSetup.class.getMethod("builder", pipelineType);
        }
        if (!Boolean.TRUE.equals(pipelineType.getMethod("isCull").invoke(pipeline)))
            throw new IllegalStateException("Expected culled item pipeline");
        return (RenderSetup.RenderSetupBuilder) factory.invoke(null, pipeline);
    }
}
