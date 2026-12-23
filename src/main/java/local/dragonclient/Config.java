package local.dragonclient;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("dragonclient.properties");
    private static final Properties P = new Properties();

    public static void load() {
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) {
                P.load(r);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        // Values you can edit in the file, then restart.
        P.putIfAbsent("zoom.factor", "4");
        P.putIfAbsent("time.value", "6000");
        P.putIfAbsent("swing.ticks", "10");
        P.putIfAbsent("viewmodel.x", "0.0");
        P.putIfAbsent("viewmodel.y", "0.0");
        P.putIfAbsent("viewmodel.z", "-0.2");
        P.putIfAbsent("viewmodel.scale", "0.8");
        P.putIfAbsent("crosshair.size", "4");
        P.putIfAbsent("crosshair.color", "FFC478FF");
        P.putIfAbsent("on.Animations", "true");
        P.putIfAbsent("on.Embers", "true");
        P.putIfAbsent("on.Intro", "true");
        P.putIfAbsent("on.Home screen", "true");
        P.putIfAbsent("on.Theme menus", "true");
        P.putIfAbsent("on.Watermark", "true");
        P.putIfAbsent("accent", "FFC478FF");
        P.putIfAbsent("sky.color", "FF2A1048");
        P.putIfAbsent("circle.style", "0");
        P.putIfAbsent("circle.size", "1.2");
        P.putIfAbsent("circle.seconds", "1.2");
        P.putIfAbsent("hat.size", "1.0");
        P.putIfAbsent("outline.width", "2");
        P.putIfAbsent("aura.count", "2");
        P.putIfAbsent("hit.count", "14");
        P.putIfAbsent("particles.count", "12");
        P.putIfAbsent("crosshair.gap", "0");
        ON.clear();
        version++;
        save();
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            P.store(w, "dragonclient");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static final java.util.HashMap<String, Boolean> ON = new java.util.HashMap<>();
    public static int version;

    public static boolean on(String module) {
        Boolean cached = ON.get(module);
        if (cached == null) {
            cached = Boolean.parseBoolean(P.getProperty("on." + module, "false"));
            ON.put(module, cached);
        }
        return cached;
    }

    public static void toggle(String module) {
        P.setProperty("on." + module, Boolean.toString(!on(module)));
        ON.clear();
        version++;
        save();
    }

    public static String get(String key) {
        return P.getProperty(key);
    }

    public static void set(String key, String value) {
        P.setProperty(key, value);
        ON.clear();
        version++;
    }

    public static float num(String key, float fallback) {
        try {
            return Float.parseFloat(P.getProperty(key));
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    public static int color(String key, int fallback) {
        try {
            return (int) Long.parseLong(P.getProperty(key), 16);
        } catch (RuntimeException e) {
            return fallback;
        }
    }
}
