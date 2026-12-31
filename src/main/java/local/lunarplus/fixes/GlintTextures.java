package local.lunarplus.fixes;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.moonsworth.lunar.client.piqhypuuolvwsw.wqzwxpigjlvrcb.otgxkjehtlkdce;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.List;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.PreparedRenderType.Texture;
import net.minecraft.resources.Identifier;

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
    private static boolean unavailable;

    public static int layer(List<Texture> layers) {
        for (int i = 0; i < layers.size(); i++)
            if ("GlintSampler".equals(layers.get(i).name())) return i;
        return layers.size() == 1 && "Sampler0".equals(layers.getFirst().name()) ? 0 : -1;
    }

    public static Texture tint(Texture original, boolean armor) {
        if (unavailable) return original;
        try {
            // Modern Lunar uses a single glintColor option, exposed by the same service as its item renderer.
            if (!otgxkjehtlkdce.active() || !otgxkjehtlkdce.apqwrvreezndnm()) return original;
            int argb = otgxkjehtlkdce.gvkpiwtkagaizc();
            return (armor ? ARMOR : ITEM).prepare(original, argb, armor
                    ? ItemFeatureRenderer.ENCHANTED_GLINT_ARMOR : ItemFeatureRenderer.ENCHANTED_GLINT_ITEM);
        } catch (IOException | RuntimeException | LinkageError incompatible) {
            unavailable = true;
            System.err.println("[Lunar Plus Only] Falling back to vanilla equipment glint: "
                    + incompatible.getClass().getSimpleName());
            return original;
        }
    }

    private Texture prepare(Texture original, int argb, Identifier file) throws IOException {
        var device = RenderSystem.getDevice();
        if (source != original.textureView() || view == null || view.isClosed()) {
            release();
            try (InputStream input = Minecraft.getInstance().getResourceManager().open(file)) {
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
            source = original.textureView();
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
        return new Texture(original.name(), view, original.sampler());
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
        ARMOR.release();
        ITEM.release();
        unavailable = false;
    }
}
