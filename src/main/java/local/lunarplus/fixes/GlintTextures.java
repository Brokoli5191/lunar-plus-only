package local.lunarplus.fixes;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.frontend.FrontendCommandEncoder;
import com.moonsworth.lunar.client.piqhypuuolvwsw.wqzwxpigjlvrcb.otgxkjehtlkdce;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.function.Function;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.PreparedRenderType.Texture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Keep the original UV transform, glint strength, texture pattern and sampler. */
public final class GlintTextures {
    private static final GlintTextures ARMOR = new GlintTextures();
    private static final GlintTextures ITEM = new GlintTextures();
    private GpuTextureView source, view;
    private GpuTexture texture;
    private int[] pattern;
    private ByteBuffer pixels;
    private int width, height, color;
    private boolean uploaded;
    private static GlintSource textures;
    private static volatile GpuTextureView armorBase;
    private static GpuTextureView itemBase;
    private static boolean colored, loadFailed, colorFailed;

    /** The only place where new GPU work is allowed. Vanilla needs its original textures
     * even if the colorizer is off or our tinted textures are already cached. */
    public static void beginFrame(Minecraft client) {
        colored = false;
        if (loadFailed || client == null || !client.isGameLoadFinished()) {
            invalidate();
            return;
        }
        var device = RenderSystem.tryGetDevice();
        if (device == null) {
            invalidate();
            return;
        }
        try {
            if (device.createCommandEncoder() instanceof FrontendCommandEncoder encoder
                    && encoder.isInRenderPass()) {
                invalidate();
                return;
            }
            if (textures == null || textures.manager != client.getTextureManager()) {
                invalidate();
                textures = new GlintSource(client.getTextureManager());
            }
            preload(textures);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError incompatible) {
            invalidate();
            loadFailed = true;
            System.err.println("[Lunar Plus Only] Glint preload failed. Using the original shield material: "
                    + incompatible.getClass().getSimpleName());
            return;
        }
        if (colorFailed || !shieldReady() || itemBase == null || itemBase.isClosed()) return;
        try {
            if (otgxkjehtlkdce.active() && otgxkjehtlkdce.apqwrvreezndnm())
                colorize(device, client.getResourceManager(), otgxkjehtlkdce.gvkpiwtkagaizc());
        } catch (IOException | RuntimeException | LinkageError incompatible) {
            colorFailed = true;
            System.err.println("[Lunar Plus Only] Using vanilla glint: " + incompatible.getClass().getSimpleName());
        }
    }

    static void preload(Function<Identifier, GpuTextureView> lookup) {
        // Release, reload and manager changes invalidate both references. Reuse valid
        // views between frames instead of making four reflective calls per frame.
        if (shieldReady() && itemBase != null && !itemBase.isClosed()) return;
        var armor = lookup.apply(ItemFeatureRenderer.ENCHANTED_GLINT_ARMOR);
        itemBase = lookup.apply(ItemFeatureRenderer.ENCHANTED_GLINT_ITEM);
        armorBase = armor;
    }

    static void colorize(GpuDevice device, ResourceProvider resources, int argb) throws IOException {
        ARMOR.prepare(device, resources, armorBase, argb, ItemFeatureRenderer.ENCHANTED_GLINT_ARMOR);
        ITEM.prepare(device, resources, itemBase, argb, ItemFeatureRenderer.ENCHANTED_GLINT_ITEM);
        colored = true;
    }

    public static boolean shieldReady() {
        var current = armorBase;
        return current != null && !current.isClosed();
    }

    public static void invalidate(Identifier file) {
        if (file.equals(ItemFeatureRenderer.ENCHANTED_GLINT_ARMOR)
                || file.equals(ItemFeatureRenderer.ENCHANTED_GLINT_ITEM)) invalidate();
    }

    public static void invalidate() {
        armorBase = null;
        itemBase = null;
        colored = false;
    }

    public static int layer(List<Texture> layers) {
        for (int i = 0; i < layers.size(); i++)
            if ("GlintSampler".equals(layers.get(i).name())) return i;
        return layers.size() == 1 && "Sampler0".equals(layers.getFirst().name()) ? 0 : -1;
    }

    /** Called inside RenderSetup.prepareTextures. Only read an existing view here. */
    public static Texture tint(Texture original, boolean armor) {
        var cached = armor ? ARMOR : ITEM;
        if (!colored || cached.source != original.textureView() || cached.view == null
                || cached.view.isClosed()) return original;
        return new Texture(original.name(), cached.view, original.sampler());
    }

    private void prepare(GpuDevice device, ResourceProvider resources, GpuTextureView original,
                         int argb, Identifier file) throws IOException {
        if (source != original || view == null || view.isClosed()) {
            release();
            try (InputStream input = resources.open(file)) {
                BufferedImage image = ImageIO.read(input);
                if (image == null || (long) image.getWidth() * image.getHeight() > 4194304)
                    throw new IOException("Unsupported glint texture");
                width = image.getWidth();
                height = image.getHeight();
                pattern = image.getRGB(0, 0, width, height, null, 0, width);
                pixels = ByteBuffer.allocateDirect(width * height * 4);
            }
            texture = device.createTexture("Plus Only glint", GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING,
                    GpuFormat.RGBA8_UNORM, width, height, 1, 1);
            view = device.createTextureView(texture);
            source = original;
        }
        if (!uploaded || argb != color) {
            pixels.clear();
            for (int pixel : pattern) pixels.putInt(rgba(pixel, argb));
            pixels.flip();
            var encoder = device.createCommandEncoder();
            encoder.writeToTexture(texture, pixels, 0, 0, 0, 0, width, height);
            encoder.submit();
            uploaded = true;
            color = argb;
        }
    }

    // Glint is an additive layer. Preserve the brightness variation of the active resource pack.
    static int rgba(int pixel, int argb) {
        int value = Math.max(pixel & 255, Math.max(pixel >>> 8 & 255, pixel >>> 16 & 255));
        value = value * (argb >>> 24) / 255;
        int red = (argb >>> 16 & 255) * value / 255;
        int green = (argb >>> 8 & 255) * value / 255;
        int blue = (argb & 255) * value / 255;
        return red << 24 | green << 16 | blue << 8 | pixel >>> 24;
    }

    private void release() {
        if (view != null) view.close();
        if (texture != null) texture.close();
        view = null;
        source = null;
        texture = null;
        pattern = null;
        pixels = null;
        uploaded = false;
    }

    public static void close() {
        invalidate();
        textures = null;
        ARMOR.release();
        ITEM.release();
        loadFailed = colorFailed = false;
    }
}
