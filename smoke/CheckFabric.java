package check;

import java.util.*;
import java.nio.file.*;
import net.fabricmc.loader.impl.game.GameProvider;
import net.fabricmc.loader.impl.game.patch.GameTransformer;
import net.fabricmc.loader.impl.launch.FabricLauncher;
import net.fabricmc.loader.impl.metadata.BuiltinModMetadata;
import net.fabricmc.loader.impl.util.Arguments;

/** Provides only the version, Lunar libraries and a check in place of Minecraft's main method. */
public final class CheckFabric implements GameProvider {
    private final String version = System.getProperty("check.version");
    private final List<Path> paths = Arrays.stream(System.getProperty("check.libraries").split(";")).map(Path::of).toList();
    private final GameTransformer transformer = new GameTransformer();
    public String getGameId() { return "minecraft"; }
    public String getGameName() { return "Lunar loading test"; }
    public String getRawGameVersion() { return version; }
    public String getNormalizedGameVersion() { return version; }
    public Collection<BuiltinMod> getBuiltinMods() {
        return List.of(new BuiltinMod(paths, new BuiltinModMetadata.Builder("minecraft", version).build()));
    }
    public String getEntrypoint() { return "check.CheckFabric"; }
    public Path getLaunchDirectory() { return Path.of("").toAbsolutePath(); }
    public boolean requiresUrlClassLoader() { return false; }
    public boolean canOpenErrorGui() { return false; }
    public Set<BuiltinTransform> getBuiltinTransforms(String name) { return Set.of(); }
    public boolean isEnabled() { return true; }
    public boolean locateGame(FabricLauncher launcher, String[] args) { return true; }
    public void initialize(FabricLauncher launcher) { transformer.locateEntrypoints(launcher, paths); }
    public GameTransformer getEntrypointTransformer() { return transformer; }
    public void unlockClassPath(FabricLauncher launcher) { paths.forEach(p -> launcher.addToClassPath(p)); }
    public Arguments getArguments() { return new Arguments(); }
    public String[] getLaunchArguments(boolean sanitize) { return new String[0]; }
    public void launch(ClassLoader cl) {
        try {
            Class.forName("probe.WardrobeProbe", true, cl).getMethod("run").invoke(null);
            for (String target : List.of(
                    "com.moonsworth.lunar.client.szqtukmelnhzeu.nfqkzzifmvsonp.dqbagfpszzxphi.rvcbflfivcgxqe",
                    "com.moonsworth.lunar.client.zbyormkebtwscz.pctwyrwcbbpreg.hltwtutvxkhjxp",
                    "net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer",
                    "net.minecraft.client.renderer.rendertype.RenderSetup",
                    "net.minecraft.client.renderer.texture.TextureManager",
                    "net.minecraft.client.ClientRecipeBook",
                    "net.minecraft.client.gui.screens.recipebook.RecipeBookComponent",
                    "net.minecraft.stats.ServerRecipeBook")) {
                Class.forName(target, false, cl);
                var file = Path.of(".mixin.out/class/" + target.replace('.', '/') + ".class");
                if (!Files.isRegularFile(file) || !new String(Files.readAllBytes(file),
                        java.nio.charset.StandardCharsets.ISO_8859_1).contains("plusOnly$"))
                    throw new AssertionError("Mixin missing on " + target);
                System.out.println("PASS transformed " + target);
            }
            System.out.println("PASS Plus Only on Fabric " + version);
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
