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
                    "com.moonsworth.lunar.client.fezrnkshcocqyz.ptqluowbnpxkso.ymcojylhbgyccw",
                    "net.minecraft.client.gui.screens.multiplayer.ServerSelectionList",
                    "net.minecraft.client.gui.screens.inventory.AbstractContainerScreen",
                    "net.minecraft.client.Minecraft",
                    "net.minecraft.client.Camera",
                    "net.minecraft.client.player.KeyboardInput",
                    "net.minecraft.client.player.LocalPlayer",
                    "net.minecraft.client.MouseHandler",
                    "com.moonsworth.lunar.client.szqtukmelnhzeu.nfqkzzifmvsonp.dqbagfpszzxphi.rvcbflfivcgxqe",
                    "com.moonsworth.lunar.client.zbyormkebtwscz.pctwyrwcbbpreg.hltwtutvxkhjxp",
                    "com.moonsworth.lunar.client.zbyormkebtwscz.pctwyrwcbbpreg.iuwrzvtzosljcy",
                    "com.moonsworth.lunar.client.zbyormkebtwscz.pctwyrwcbbpreg.sbewvddcffqeum",
                    "net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer",
                    "net.minecraft.client.renderer.GameRenderer",
                    "net.minecraft.client.renderer.fog.environment.LavaFogEnvironment",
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
            checkShieldMarker(cl);
            checkExtras(cl);
            checkLavaFog(cl);
            System.out.println("PASS Plus Only on Fabric " + version);
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private static void checkExtras(ClassLoader cl) throws ReflectiveOperationException {
        var type = Class.forName("local.lunarplus.sort.InventoryOrder", true, cl);
        var hover = type.getDeclaredField("HOVER");
        hover.setAccessible(true);
        if (hover.get(null) == null) throw new AssertionError("Slot lookup missing");
        var field = Class.forName("net.minecraft.client.gui.screens.multiplayer.ServerSelectionList", true, cl)
                .getDeclaredField("THREAD_POOL");
        field.setAccessible(true);
        var pool = (java.util.concurrent.ThreadPoolExecutor) field.get(null);
        int expected = Runtime.getRuntime().availableProcessors() >= 4 ? 8 : 5;
        if (pool.getCorePoolSize() != expected || pool.getPoolSize() != 0)
            throw new AssertionError("Unexpected server list scheduling");
        for (String name : List.of("CameraCard", "SortCard")) {
            var card = Class.forName("local.lunarplus.modules.ExtraModules$" + name, false, cl);
            if (!Class.forName("com.moonsworth.lunar.client.szqtukmelnhzeu.rryjgwqvmdohei", false, cl)
                    .isAssignableFrom(card)) throw new AssertionError("Missing card " + name);
        }
        System.out.println("PASS slot lookup, Lunar module types and idle server queue (" + expected + ")");
    }

    private static void checkShieldMarker(ClassLoader loader) throws ReflectiveOperationException {
        var type = Class.forName("com.moonsworth.lunar.client.zbyormkebtwscz.pctwyrwcbbpreg.iuwrzvtzosljcy", true, loader);
        var ctor = Arrays.stream(type.getConstructors()).filter(c -> c.getParameterCount() == 3).findFirst().orElseThrow();
        Object shield = ctor.newInstance(null, null, null);
        Object other = ctor.newInstance(null, null, null);
        var marker = Class.forName("local.lunarplus.fixes.ShieldFoil", true, loader);
        var read = marker.getMethod("plusOnly$isShield");
        if ((boolean) read.invoke(shield)) throw new AssertionError("Unexpected shield flag");
        marker.getMethod("plusOnly$markShield").invoke(shield);
        if (!(boolean) read.invoke(shield) || (boolean) read.invoke(other))
            throw new AssertionError("Shared glint state");
        System.out.println("PASS independent shield and other item submissions");
    }

    // Exercise the actual post-vanilla hook exported by Fabric, with a live slider stub.
    private static void checkLavaFog(ClassLoader loader) throws ReflectiveOperationException {
        var envType = Class.forName("net.minecraft.client.renderer.fog.environment.LavaFogEnvironment", true, loader);
        var dataType = Class.forName("net.minecraft.client.renderer.fog.FogData", true, loader);
        var holder = Class.forName("local.lunarplus.fixes.LavaFog", true, loader);
        var option = Class.forName("local.lunarplus.fixes.LavaFog$Setting", true, loader);
        var lunar = Class.forName("com.moonsworth.lunar.client.szqtukmelnhzeu.nfqkzzifmvsonp.dqbagfpszzxphi.rvcbflfivcgxqe", false, loader);
        if (!option.isAssignableFrom(lunar)) throw new AssertionError("Missing Lunar slider binding");
        var instance = envType.getConstructor().newInstance();
        var apply = Arrays.stream(envType.getDeclaredMethods())
                .filter(m -> m.getName().endsWith("plusOnly$applyLavaDensity")).findFirst().orElseThrow();
        apply.setAccessible(true);
        float[] current = { 1f };
        Object slider = java.lang.reflect.Proxy.newProxyInstance(loader, new Class<?>[] {option},
                (proxy, method, args) -> current[0]);
        holder.getMethod("bind", option).invoke(null, slider);
        // density, vanilla start, vanilla end, expected start, expected end
        for (float[] sample : new float[][] {
                {1f, 0.25f, 1f, 0.25f, 1f}, {0f, 0.25f, 1f, 272f, 288f},
                {0.003f, 0f, 5f, 272f, 288f}, {0.1f, 0.25f, 1f, 2.5f, 10f},
                {0.5f, 0f, 5f, 0f, 10f}, {1.8f, 0.25f, 1f, 0.25f / 1.8f, 1f / 1.8f},
                {0f, -8f, 128f, -8f, 128f}, {Float.NaN, 0.25f, 1f, 0.25f, 1f}}) {
            current[0] = sample[0];
            Object fog = dataType.getConstructor().newInstance();
            dataType.getField("environmentalStart").setFloat(fog, sample[1]);
            for (String end : List.of("environmentalEnd", "cloudEnd", "skyEnd"))
                dataType.getField(end).setFloat(fog, sample[2]);
            dataType.getField("renderDistanceEnd").setFloat(fog, 256f);
            apply.invoke(instance, fog, null, null, 256f, null, null);
            if (dataType.getField("environmentalStart").getFloat(fog) != sample[3] ||
                    dataType.getField("renderDistanceEnd").getFloat(fog) != 256f)
                throw new AssertionError("Wrong lava or view distance for " + current[0]);
            for (String end : List.of("environmentalEnd", "cloudEnd", "skyEnd"))
                if (dataType.getField(end).getFloat(fog) != sample[4])
                    throw new AssertionError("Wrong " + end + " for " + current[0]);
        }
        System.out.println("PASS lava 0.00 to 1.80, fire resistance, spectator, unchanged view limit");
    }
}
