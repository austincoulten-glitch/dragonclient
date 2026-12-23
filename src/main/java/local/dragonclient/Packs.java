package local.dragonclient;

import java.util.Map;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Modules that work by switching a small built-in resource pack on and off. */
public final class Packs {
    private static final Map<String, String> PACKS = Map.of(
            "Clear glass", "clear_glass", "Hide plants", "hide_plants", "Clear water", "clear_water",
            "Custom totem", "custom_totem", "Knives", "knives", "Glint color", "glint",
            "No bedrock", "no_bedrock");

    public static void register() {
        FabricLoader.getInstance().getModContainer("dragonclient").ifPresent(mod -> PACKS.forEach((name, path) ->
                ResourceLoader.registerBuiltinPack(Identifier.of("dragonclient", path), mod,
                        Text.literal("dragonclient " + name), PackActivationType.NORMAL)));
    }

    private static int lastVersion = -1;
    private static int ticks;

    public static void tick(MinecraftClient client) {
        // Only look when a setting changed (and once in a while), never every tick.
        if (Config.version == lastVersion && ++ticks % 400 != 0) return;
        // Wait until menus are closed so switching several at once reloads only once.
        if (client.getOverlay() != null || client.currentScreen instanceof MenuScreen) return;
        lastVersion = Config.version;
        ResourcePackManager manager = client.getResourcePackManager();
        java.util.Collection<String> ids = manager.getIds();
        java.util.Collection<String> enabledIds = manager.getEnabledIds();
        boolean changed = false;
        for (Map.Entry<String, String> pack : PACKS.entrySet()) {
            String id = "dragonclient:" + pack.getValue();
            if (!ids.contains(id)) continue;
            boolean enabled = enabledIds.contains(id);
            if (Config.on(pack.getKey()) != enabled) {
                changed |= enabled ? manager.disable(id) : manager.enable(id);
            }
        }
        if (changed) client.reloadResources();
    }
}
