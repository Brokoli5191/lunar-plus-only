package local.lunarplus.fixes;

import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.io.InputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.PreparedRenderType.Texture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceProvider;

/** A cold first draw, a color change, and a pack reload with a strict stand-in for the GPU.
 * Reads the actual armor and item textures from the game jar. */
public final class GlintProbe {
    private final Map<Identifier, GpuTextureView> loaded = new HashMap<>();
    private boolean drawing;
    private int writes;

    private static <T> T stub(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type }, handler));
    }

    private void beforeDraw() {
        if (drawing) throw new AssertionError("Texture work with a render pass open");
    }

    private GpuTextureView view() {
        return stub(GpuTextureView.class, (p, method, args) -> switch (method.getName()) {
            case "isClosed" -> false;
            case "close" -> null;
            default -> throw new AssertionError(method);
        });
    }

    private GpuTextureView lookup(Identifier key) {
        return loaded.computeIfAbsent(key, id -> {
            beforeDraw();
            return view();
        });
    }

    private final ResourceProvider resources = stub(ResourceProvider.class, (p, method, args) -> {
        beforeDraw();
        if (!method.getName().equals("open")) throw new AssertionError(method);
        Identifier id = (Identifier) args[0];
        InputStream input = getClass().getResourceAsStream("/assets/" + id.getNamespace() + "/" + id.getPath());
        if (input == null) throw new AssertionError(id);
        return input;
    });

    private final GpuDevice device = stub(GpuDevice.class, (p, method, args) -> {
        beforeDraw();
        return switch (method.getName()) {
            case "createTextureView" -> view();
            case "createTexture" -> stub(GpuTexture.class, (texture, operation, parameters) -> {
                beforeDraw();
                if (!operation.getName().equals("close")) throw new AssertionError(operation);
                return null;
            });
            case "createCommandEncoder" -> stub(CommandEncoder.class, (encoder, operation, parameters) -> {
                beforeDraw();
                if (operation.getName().equals("writeToTexture")) writes++;
                else if (!operation.getName().equals("submit")) throw new AssertionError(operation);
                return null;
            });
            default -> throw new AssertionError(method);
        };
    });

    private void draw(boolean ready, boolean tinted) {
        drawing = true;
        try {
            if (GlintTextures.shieldReady() != ready) throw new AssertionError("Wrong shield fallback");
            if (!ready) return;
            for (boolean armor : new boolean[] { true, false }) {
                var base = lookup(armor ? ItemFeatureRenderer.ENCHANTED_GLINT_ARMOR
                        : ItemFeatureRenderer.ENCHANTED_GLINT_ITEM);
                var binding = new Texture("GlintSampler", base, null);
                if ((GlintTextures.tint(binding, armor) != binding) != tinted)
                    throw new AssertionError("Unexpected tint state");
            }
        } finally {
            drawing = false;
        }
    }

    public static void verify() throws ReflectiveOperationException, java.io.IOException {
        new GlintSource(null); // Resolve the public texture API in the game version under test.
        var test = new GlintProbe();
        test.draw(false, false);
        GlintTextures.preload(test::lookup);
        test.draw(true, false);
        for (int i = 0; i < 120; i++) {
            GlintTextures.preload(id -> { throw new AssertionError("Repeated lookup for " + id); });
        }
        for (int color : new int[] {0xffff0000, 0xffff0000, 0xff00ff00}) {
            GlintTextures.invalidate();
            GlintTextures.preload(test::lookup);
            GlintTextures.colorize(test.device, test.resources, color);
            test.draw(true, true);
        }
        if (test.writes != 4) throw new AssertionError("Re-uploaded unchanged colors");
        GlintTextures.invalidate(ItemFeatureRenderer.ENCHANTED_GLINT_ARMOR);
        test.loaded.clear();
        test.draw(false, false);
        GlintTextures.preload(test::lookup);
        GlintTextures.colorize(test.device, test.resources, 0xff00ff00);
        test.draw(true, true);
        if (test.writes != 6) throw new AssertionError("Stale textures after reload");
        GlintTextures.close();
        test.draw(false, false);
        System.out.println("PASS cold glint cache, color change, reload, no uploads while drawing");
    }
}
