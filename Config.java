package me.visuals;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static final String[] HATS = {"Off", "Crown", "Top hat", "Santa hat", "Halo"};
    public static final String[] WINGS = {"Off", "Angel", "Demon"};
    public static final String[] KILLS = {"Off", "Explosion", "Hearts", "Soul spiral"};
    public static final String[] COLOR_NAMES = {"Purple", "Red", "Cyan", "Gold", "Green", "White"};
    public static final int[] COLORS = {0x9B30FF, 0xFF3344, 0x22E0FF, 0xFFC827, 0x33FF77, 0xFFFFFF};

    public static int hat = 1, wings = 1, kill = 1, color = 0;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("visuals.properties");

    public static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
        } catch (IOException ignored) {
            return;
        }
        hat = read(p, "hat", HATS.length, hat);
        wings = read(p, "wings", WINGS.length, wings);
        kill = read(p, "kill", KILLS.length, kill);
        color = read(p, "color", COLORS.length, color);
    }

    private static int read(Properties p, String key, int size, int fallback) {
        try {
            return Math.floorMod(Integer.parseInt(p.getProperty(key)), size);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("hat", Integer.toString(hat));
        p.setProperty("wings", Integer.toString(wings));
        p.setProperty("kill", Integer.toString(kill));
        p.setProperty("color", Integer.toString(color));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Visuals");
        } catch (IOException ignored) {
        }
    }
}
