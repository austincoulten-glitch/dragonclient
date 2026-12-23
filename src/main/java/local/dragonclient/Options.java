package local.dragonclient;

import java.util.function.Function;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.sound.SoundCategory;

/** Modules that change a game option while on, then put your own value back. */
public final class Options {
    private static int n;

    public static void tick(MinecraftClient client) {
        if (n++ % 10 != 0) return;
        GameOptions o = client.options;
        apply("Menu blur", "blur", o.getMenuBackgroundBlurriness(), 0, Integer::valueOf);
        apply("Lower detail", "shadows", o.getEntityShadows(), false, Boolean::valueOf);
        apply("Lower detail", "distance", o.getViewDistance(), 6, Integer::valueOf);
        apply("Lower detail", "blend", o.getBiomeBlendRadius(), 0, Integer::valueOf);
        apply("HD look", "hd_blend", o.getBiomeBlendRadius(), 7, Integer::valueOf);
        apply("HD look", "hd_entities", o.getEntityDistanceScaling(), 1.5, Double::valueOf);
        apply("Legacy visuals", "legacy_ao", o.getAo(), false, Boolean::valueOf);
        apply("Sound filters", "weather", o.getSoundVolumeOption(SoundCategory.WEATHER), 0.0, Double::valueOf);
        apply("Sound filters", "ambient", o.getSoundVolumeOption(SoundCategory.AMBIENT), 0.0, Double::valueOf);
    }

    private static <T> void apply(String module, String name, SimpleOption<T> option, T wanted,
            Function<String, T> parse) {
        String key = "saved." + name;
        String saved = Config.get(key);
        boolean stored = saved != null && !saved.isEmpty();
        if (Config.on(module)) {
            if (!stored) {
                Config.set(key, String.valueOf(option.getValue()));
                Config.save();
                option.setValue(wanted);
            }
        } else if (stored) {
            option.setValue(parse.apply(saved));
            Config.set(key, "");
            Config.save();
        }
    }
}
