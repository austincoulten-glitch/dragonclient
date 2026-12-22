package local.dragonclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

/** Shared colors and drawing helpers. */
public final class Theme {
    public static final int PANEL = 0xF0140A20;
    public static final int ROW = 0xFF221335;
    public static final int ROW_HOVER = 0xFF33194F;
    public static final int PURPLE = 0xFF9650E6;
    public static final int LIGHT = 0xFFC478FF;
    public static final int TEXT = 0xFFF2E9FF;
    public static final int MUTED = 0xFF7D6B96;
    private static final Identifier LOGO = Identifier.of("dragonclient", "logo.png");

    public static long now() {
        return Util.getMeasuringTimeMs();
    }

    /** 0 to 1 with a soft stop. Always 1 when animations are off. */
    public static float ease(long since, float duration) {
        if (!Config.on("Animations")) return 1f;
        float t = Math.max(0f, Math.min(1f, (now() - since) / duration));
        return 1f - (1f - t) * (1f - t) * (1f - t);
    }

    public static int mix(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int x = (a >>> shift) & 255;
            int y = (b >>> shift) & 255;
            out |= ((int) (x + (y - x) * t) & 255) << shift;
        }
        return out;
    }

    public static void logo(DrawContext context, int x, int y, int size) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, x, y, 0f, 0f, size, size, size, size);
    }

    /** Glowing sparks that drift upward. */
    public static void embers(DrawContext context, int width, int height) {
        if (!Config.on("Embers")) return;
        long t = now();
        for (int i = 0; i < 60; i++) {
            float speed = 0.012f + (i % 7) * 0.004f;
            int y = height - (int) ((t * speed + i * 97) % (height + 20));
            int x = (int) ((i * 131 % Math.max(1, width)) + Math.sin(t / 700.0 + i) * 8);
            int size = 1 + i % 3 / 2;
            int alpha = 60 + (int) (60 * (1 + Math.sin(t / 300.0 + i * 2)));
            context.fill(x, y, x + size, y + size, (alpha << 24) | 0xC478FF);
        }
    }

    public static void background(DrawContext context, int width, int height) {
        context.fillGradient(0, 0, width, height, 0xE0080410, 0xF0260C40);
        embers(context, width, height);
    }

    public static void frame(DrawContext context, int x, int y, int w, int h) {
        float pulse = Config.on("Animations") ? (float) (0.5 + 0.5 * Math.sin(now() / 600.0)) : 0.5f;
        int edge = mix(PURPLE, LIGHT, pulse);
        context.fill(x - 1, y - 1, x + w + 1, y + h + 1, edge);
        context.fill(x, y, x + w, y + h, PANEL);
    }
}
