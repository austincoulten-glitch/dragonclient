package local.dragonclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.debug.DebugHudEntries;
import net.minecraft.client.gui.hud.debug.DebugHudEntryVisibility;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Identifier;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import org.lwjgl.glfw.GLFW;

public class DragonClient implements ClientModInitializer {
    public static KeyBinding zoomKey;
    public static KeyBinding freeLookKey;
    private static KeyBinding menuKey;
    private boolean addedNightVision;
    private boolean chunkBorders;
    private Object lastWorld;
    private boolean introShown;
    private boolean titled;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("dragonclient", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("Open dragonclient menu", GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("Zoom (hold)", GLFW.GLFW_KEY_C, category));
        freeLookKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("Free look (hold)", GLFW.GLFW_KEY_LEFT_ALT, category));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        Effects.register();
        Extras.register();
        World.register();
        Packs.register();
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer<?> player) {
                helper.register(new Cosmetics(player));
            }
        });
    }

    private void tick(MinecraftClient client) {
        if (!titled && client.getOverlay() == null) {
            client.getWindow().setTitle("dragonclient");
            titled = true;
        }
        while (menuKey.wasPressed()) {
            client.setScreen(new MenuScreen(null));
        }
        // Play the dragonclient intro once, when the title screen first appears.
        if (!introShown && client.getOverlay() == null && client.currentScreen instanceof TitleScreen title) {
            introShown = true;
            if (Config.on("Intro")) client.setScreen(new IntroScreen(Config.on("Home screen") ? new HomeScreen() : title));
        }
        if (client.currentScreen instanceof TitleScreen && client.getOverlay() == null
                && Config.on("Home screen") && !HomeScreen.classic) {
            client.setScreen(new HomeScreen());
        }
        if (client.world != lastWorld) {
            lastWorld = client.world;
            addedNightVision = false;
        }
        Extras.tick(client);
        Options.tick(client);
        Packs.tick(client);
        if (!FreeLook.active()) FreeLook.yaw = FreeLook.pitch = 0f;
        if (client.player == null) {
            return;
        }
        if (!client.isPaused()) {
            Effects.tick(client);
            World.tick(client);
        }

        // Fullbright: a night vision effect that exists only on your screen.
        if (Config.on("Fullbright")) {
            if (addedNightVision || !client.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                client.player.addStatusEffect(
                        new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
                addedNightVision = true;
            }
        } else if (addedNightVision) {
            client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            addedNightVision = false;
        }

        if (Config.on("Chunk borders") != chunkBorders) {
            chunkBorders = Config.on("Chunk borders");
            client.debugHudEntryList.setEntryVisibility(DebugHudEntries.CHUNK_BORDERS,
                    chunkBorders ? DebugHudEntryVisibility.ALWAYS_ON : DebugHudEntryVisibility.NEVER);
        }
    }
}
