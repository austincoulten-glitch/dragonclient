package local.dragonclient;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;

/** HUD readouts, hidden clouds and borderless fullscreen. */
public final class Extras {
    private static boolean borderless;
    private static final int[] oldX = new int[1], oldY = new int[1], oldW = new int[1], oldH = new int[1];

    public static void register() {
        HudElementRegistry.addLast(Identifier.of("dragonclient", "hud"), (context, counter) -> hud(context));
    }

    private static void hud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        if (Config.on("Watermark")) UI.brand(context, context.getScaledWindowWidth() - UI.width("dragonclient") - 31, 6);
        if (Config.on("Target") && client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity living) {
            int w = 120;
            int x = context.getScaledWindowWidth() / 2 - w / 2;
            context.fill(x - 1, 7, x + w + 1, 35, Theme.PURPLE);
            context.fill(x, 8, x + w, 34, Theme.PANEL);
            String name = client.textRenderer.trimToWidth(living.getName().getString(), w - 8);
            context.drawTextWithShadow(client.textRenderer, name, x + 4, 12, Theme.TEXT);
            float health = Math.max(0f, Math.min(1f, living.getHealth() / living.getMaxHealth()));
            context.fill(x + 4, 25, x + w - 4, 30, Theme.ROW_HOVER);
            context.fill(x + 4, 25, x + 4 + (int) ((w - 8) * health), 30, Theme.LIGHT);
        }
        if (Config.on("Your name")) {
            context.drawTextWithShadow(client.textRenderer, client.player.getName().getString(), 6,
                    context.getScaledWindowHeight() - 14, Theme.LIGHT);
        }
        if (Config.on("Light levels")) {
            BlockPos pos = client.player.getBlockPos();
            int block = client.world.getLightLevel(LightType.BLOCK, pos);
            int sky = client.world.getLightLevel(LightType.SKY, pos);
            context.drawTextWithShadow(client.textRenderer, "Light: " + block + " block, " + sky + " sky",
                    6, 6, Theme.LIGHT);
        }
    }

    public static void tick(MinecraftClient client) {
        boolean hide = Config.on("Clouds");
        CloudRenderMode mode = client.options.getCloudRenderMode().getValue();
        String saved = Config.get("clouds.saved");
        if (hide && mode != CloudRenderMode.OFF) {
            Config.set("clouds.saved", mode.name());
            Config.save();
            client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        } else if (!hide && saved != null && !saved.isEmpty()) {
            client.options.getCloudRenderMode().setValue(CloudRenderMode.valueOf(saved));
            Config.set("clouds.saved", "");
            Config.save();
        }

        boolean want = Config.on("Borderless fullscreen") && !client.getWindow().isFullscreen();
        if (want == borderless) return;
        borderless = want;
        long window = client.getWindow().getHandle();
        if (want) {
            GLFW.glfwGetWindowPos(window, oldX, oldY);
            GLFW.glfwGetWindowSize(window, oldW, oldH);
            long monitor = GLFW.glfwGetPrimaryMonitor();
            GLFWVidMode video = GLFW.glfwGetVideoMode(monitor);
            if (video == null) return;
            int[] mx = new int[1], my = new int[1];
            GLFW.glfwGetMonitorPos(monitor, mx, my);
            GLFW.glfwSetWindowAttrib(window, GLFW.GLFW_DECORATED, GLFW.GLFW_FALSE);
            GLFW.glfwSetWindowPos(window, mx[0], my[0]);
            GLFW.glfwSetWindowSize(window, video.width(), video.height());
        } else {
            GLFW.glfwSetWindowAttrib(window, GLFW.GLFW_DECORATED, GLFW.GLFW_TRUE);
            GLFW.glfwSetWindowPos(window, oldX[0], oldY[0]);
            GLFW.glfwSetWindowSize(window, oldW[0], oldH[0]);
        }
    }
}
