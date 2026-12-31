package local.lunarplus;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/** Local display settings. Never read old Prometheus outfits or any account files. */
public final class Preferences {
    public static final Preferences LOCAL = new Preferences(
            Paths.get(System.getProperty("lunar.dataDir", System.getProperty("user.home") + "/.lunarclient"))
                    .resolve("settings/lunar-plus-only.properties"));
    private final Path file;
    private final Properties values = new Properties();

    public Preferences(Path file) {
        this.file = file;
        if (!Files.isRegularFile(file)) return;
        try (InputStream input = Files.newInputStream(file)) {
            values.load(input);
        } catch (IOException | IllegalArgumentException | SecurityException ex) {
            values.clear();
            System.err.println("[Lunar Plus Only] Cannot read preferences. Using defaults.");
        }
    }

    public synchronized int color(String key) {
        try {
            int rgb = Integer.parseInt(values.getProperty(key, "-1"));
            return rgb >= 0 && rgb <= 0xffffff ? rgb : -1;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    public synchronized boolean hidden(boolean fallback) {
        String value = values.getProperty("hidden");
        return "true".equals(value) || (!"false".equals(value) && fallback);
    }

    public synchronized void plus(int rgb, boolean hidden) {
        if (rgb > 0) values.setProperty("plus", Integer.toString(rgb));
        values.setProperty("hidden", Boolean.toString(hidden));
        save();
    }

    public synchronized void logo(int rgb) {
        if (rgb < 0) values.remove("logo");
        else values.setProperty("logo", Integer.toString(rgb));
        save();
    }

    public synchronized boolean cloth(String key) {
        return "true".equals(values.getProperty("cloth." + key));
    }

    public synchronized void cloth(String key, boolean on) {
        if (on == cloth(key)) return;
        if (on) values.setProperty("cloth." + key, "true");
        else values.remove("cloth." + key);
        save();
    }

    private void save() {
        try {
            Files.createDirectories(file.getParent());
            Path tmp = Files.createTempFile(file.getParent(), "lunar-plus-only-", ".tmp");
            try {
                try (OutputStream output = Files.newOutputStream(tmp)) {
                    values.store(output, "Local display preferences");
                }
                try {
                    Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException ex) {
                    Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(tmp);
            }
        } catch (IOException | SecurityException ex) {
            System.err.println("[Lunar Plus Only] Cannot save preferences. Changes apply for this session.");
        }
    }
}
