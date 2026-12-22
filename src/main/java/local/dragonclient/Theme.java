package local.dragonclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

/** Shared colors and drawing helpers. */
public final class Theme {
    public static final int PANEL = 0xE8120920;
    public static final int ROW = 0xD0241338;
    public static final int ROW_HOVER = 0xF0421E68;
    public static final int PURPLE = 0xFF9650E6;
    public static final int LIGHT = 0xFFC478FF;
    public static final int TEXT = 0xFFF2E9FF;
    public static final int MUTED = 0xFF8E7AA8;
    private static final Identifier LOGO = Identifier.of("dragonclient", "logo.png");

    public static long now() {
        return Util.getMeasuringTimeMs();
    }

    private static boolean animated() {
        return Config.on("Animations");
    }

    /** 0 to 1 with a soft stop. Always 1 when animations are off. */
    public static float ease(long since, float duration) {
        if (!animated()) return 1f;
        float t = Math.max(0f, Math.min(1f, (now() - since) / duration));
        return 1f - (1f - t) * (1f - t) * (1f - t);
    }

    /** A sine wave between -1 and 1. Still when animations are off. */
    public static float wave(double periodMs, double offset) {
        return animated() ? (float) Math.sin(now() / periodMs + offset) : 0f;
    }

    public static int alpha(int color, float a) {
        return (Math.max(0, Math.min(255, (int) (a * 255))) << 24) | (color & 0xFFFFFF);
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

    /** Soft round glow made of stacked discs. */
    public static void glow(DrawContext context, int cx, int cy, int radius, int color) {
        for (int ring = 5; ring >= 1; ring--) {
            int r = radius * ring / 5;
            for (int dy = -r; dy < r; dy += 2) {
                int half = (int) Math.sqrt(r * r - dy * dy);
                context.fill(cx - half, cy + dy, cx + half, cy + dy + 2, alpha(color, 0.035f));
            }
        }
    }

    /** Large centered title whose letters ripple and shimmer. */
    public static void title(DrawContext context, String text, int cx, int y, float scale) {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(cx, y);
        context.getMatrices().scale(scale, scale);
        int x = -font.getWidth(text) / 2;
        for (int i = 0; i < text.length(); i++) {
            String letter = text.substring(i, i + 1);
            int dy = Math.round(wave(300.0, i * 0.55) * 1.6f);
            int color = mix(PURPLE, 0xFFF0D8FF, 0.5f + 0.5f * wave(450.0, -i * 0.4));
            context.drawText(font, letter, x + 1, dy + 1, 0xFF2A0C48, false);
            context.drawText(font, letter, x, dy, color, false);
            x += font.getWidth(letter);
        }
        context.getMatrices().popMatrix();
    }

    /** Sparks that drift upward. */
    public static void embers(DrawContext context, int width, int height) {
        if (!Config.on("Embers")) return;
        long t = now();
        for (int i = 0; i < 70; i++) {
            float speed = 0.012f + (i % 7) * 0.004f;
            int y = height - (int) ((t * speed + i * 97) % (height + 20));
            int x = (int) ((i * 131 % Math.max(1, width)) + Math.sin(t / 700.0 + i) * 9);
            int size = 1 + (i % 5 == 0 ? 1 : 0);
            float a = 0.25f + 0.2f * (float) (1 + Math.sin(t / 300.0 + i * 2));
            context.fill(x - 1, y - 1, x + size + 1, y + size + 1, alpha(LIGHT, a * 0.25f));
            context.fill(x, y, x + size, y + size, alpha(LIGHT, a));
        }
    }

    /** Night sky: nebula, twinkling stars, shooting stars, crystals and two ridges. */
    public static void scene(DrawContext context, int width, int height, int mouseX, int mouseY) {
        float px = width == 0 ? 0 : (mouseX - width / 2f) / width;
        float py = height == 0 ? 0 : (mouseY - height / 2f) / height;
        context.fillGradient(0, 0, width, height, 0xFF07030F, 0xFF2B0F4A);
        glow(context, (int) (width * 0.18 - px * 12), (int) (height * 0.25 - py * 8), height / 2, 0xFF7A2CC8);
        glow(context, (int) (width * 0.85 - px * 18), (int) (height * 0.55 - py * 10), height / 2, 0xFF3C2CC8);
        for (int i = 0; i < 130; i++) {
            int x = Math.floorMod((int) (i * 193 - px * (4 + i % 3 * 6)), Math.max(1, width));
            int y = Math.floorMod((int) (i * 71 - py * (4 + i % 3 * 4)), Math.max(1, height * 3 / 4));
            context.fill(x, y, x + 1, y + 1, alpha(TEXT, 0.45f + 0.4f * wave(500.0, i * 1.7)));
        }
        if (animated()) {
            long cycle = now() % 4200;
            if (cycle < 700) {
                long n = now() / 4200;
                int sx = (int) (Math.floorMod(n * 377, (long) Math.max(1, width)) + cycle / 4);
                int sy = (int) (Math.floorMod(n * 53, (long) Math.max(1, height / 3)) + cycle / 9);
                for (int i = 0; i < 18; i++) {
                    context.fill(sx - i * 2, sy - i, sx - i * 2 + 2, sy - i + 1, alpha(TEXT, 1f - i / 18f));
                }
            }
        }
        crystal(context, (int) (width * 0.10 - px * 30), (int) (height * 0.62 + wave(900.0, 0) * 6), 14);
        crystal(context, (int) (width * 0.91 - px * 36), (int) (height * 0.28 + wave(1100.0, 2) * 7), 11);
        crystal(context, (int) (width * 0.78 - px * 22), (int) (height * 0.76 + wave(800.0, 4) * 5), 8);
        ridge(context, width, height, (int) (px * 10), 34, 0xFF1C0A30);
        ridge(context, width, height, (int) (px * 22) + 57, 18, 0xFF0C0416);
        embers(context, width, height);
    }

    private static void crystal(DrawContext context, int x, int y, int size) {
        glow(context, x, y, size * 3, LIGHT);
        for (int dy = -size; dy <= size; dy++) {
            int half = (size - Math.abs(dy)) / 2 + 1;
            context.fill(x - half, y + dy, x, y + dy + 1, 0xFFB468F0);
            context.fill(x, y + dy, x + half, y + dy + 1, 0xFF6E32B4);
        }
    }

    private static void ridge(DrawContext context, int width, int height, int shift, int base, int color) {
        for (int x = 0; x < width; x += 6) {
            double n = Math.sin((x + shift) / 47.0) * 11 + Math.sin((x + shift) / 19.0) * 6;
            int top = height - base - (int) (n / 6) * 6;
            context.fill(x, top, x + 6, height, color);
            context.fill(x, top, x + 6, top + 1, alpha(PURPLE, 0.6f));
        }
    }

    public static void frame(DrawContext context, int x, int y, int w, int h) {
        int edge = mix(PURPLE, LIGHT, 0.5f + 0.5f * wave(600.0, 0));
        for (int i = 6; i >= 2; i -= 2) {
            context.fill(x - i, y - i, x + w + i, y + h + i, alpha(edge, 0.07f));
        }
        context.fill(x - 1, y - 1, x + w + 1, y + h + 1, edge);
        context.fill(x, y, x + w, y + h, 0xFF120920);
        context.fillGradient(x, y, x + w, y + 46, 0x80522090, 0x00000000);
    }
}
