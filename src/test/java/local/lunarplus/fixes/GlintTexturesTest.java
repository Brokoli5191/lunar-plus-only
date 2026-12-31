package local.lunarplus.fixes;

import java.util.List;
import net.minecraft.client.renderer.rendertype.PreparedRenderType.Texture;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GlintTexturesTest {
    @Test void colorsPreserveBrightnessAndAlpha() {
        assertEquals(0x800000ff, GlintTextures.rgba(0xff455580, 0xffff0000));
        assertEquals(0x00ff007f, GlintTextures.rgba(0x7f11ff11, 0xff00ff00));
        assertEquals(0x000000ff, GlintTextures.rgba(0xff000000, 0xffffffff));
        assertEquals(0x000080ff, GlintTextures.rgba(0xffffffff, 0x800000ff));
    }

    @Test void separateShieldAndTrimPassesUseTheirOnlySampler() {
        var single = new Texture("Sampler0", null, null);
        assertEquals(0, GlintTextures.layer(List.of(single)));
        assertEquals(-1, GlintTextures.layer(List.of()));
        assertEquals(-1, GlintTextures.layer(List.of(single, new Texture("Sampler2", null, null))));
    }

    @Test void combinedPassNeverReplacesTheBaseArmorTexture() {
        var base = new Texture("Sampler0", null, null);
        var glow = new Texture("GlintSampler", null, null);
        assertEquals(1, GlintTextures.layer(List.of(base, glow)));
        assertEquals(0, GlintTextures.layer(List.of(glow, base)));
    }
}
