package local.lunarplus.fixes;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.lang.reflect.Method;
import java.util.function.Function;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

/** The return type of TextureManager.getTexture changed from AbstractTexture (26.3)
 * to TextureHandle (26.4). Resolve both public methods once per texture manager. */
final class GlintSource implements Function<Identifier, GpuTextureView> {
    final TextureManager manager;
    private final Method getTexture;
    private final Method getView;

    GlintSource(TextureManager manager) throws ReflectiveOperationException {
        this.manager = manager;
        getTexture = TextureManager.class.getMethod("getTexture", Identifier.class);
        Class<?> type = getTexture.getReturnType();
        getView = type.getMethod(type.isInterface() ? "textureView" : "getTextureView");
        if (getView.getReturnType() != GpuTextureView.class)
            throw new NoSuchMethodException("Unexpected glint texture view");
    }

    @Override public GpuTextureView apply(Identifier texture) {
        try {
            return (GpuTextureView) getView.invoke(getTexture.invoke(manager, texture));
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot preload " + texture, ex);
        }
    }
}
