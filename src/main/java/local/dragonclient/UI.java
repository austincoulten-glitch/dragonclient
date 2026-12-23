package local.dragonclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Smooth text and anti-aliased rounded shapes. */
public final class UI {
    private static final Style FONT =
            Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("dragonclient", "ui")));

    private static TextRenderer font() {
        return MinecraftClient.getInstance().textRenderer;
    }

    private static Text styled(String s) {
        if (TEXTS.size() > 3000) TEXTS.clear();
        return TEXTS.computeIfAbsent(s, k -> Text.literal(k).setStyle(FONT));
    }

    public static int width(String s) {
        if (WIDTHS.size() > 3000) WIDTHS.clear();
        return WIDTHS.computeIfAbsent(s, k -> font().getWidth(styled(k)));
    }

    public static void text(DrawContext c, String s, int x, int y, int color) {
        c.drawText(font(), styled(s), x, y, color, false);
    }

    public static void centered(DrawContext c, String s, int cx, int y, int color) {
        text(c, s, cx - width(s) / 2, y, color);
    }

    /** Text cut off with dots when it does not fit. */
    public static void fitted(DrawContext c, String s, int x, int y, int max, int color) {
        String out = s;
        while (out.length() > 1 && width(out) > max) out = out.substring(0, out.length() - 1);
        text(c, out.equals(s) ? s : out + "\u2026", x, y, color);
    }

    private static final Identifier CORNER = Identifier.of("dragonclient", "corner.png");
    private static final java.util.HashMap<String, Integer> WIDTHS = new java.util.HashMap<>();
    private static final java.util.HashMap<String, Text> TEXTS = new java.util.HashMap<>();

    /** Rounded rectangle at real screen resolution: 4 smooth corner sprites and 3 fills. */
    public static void round(DrawContext c, int x, int y, int w, int h, int radius, int color) {
        int s = Math.max(1, (int) MinecraftClient.getInstance().getWindow().getScaleFactor());
        c.getMatrices().pushMatrix();
        c.getMatrices().scale(1f / s, 1f / s);
        int px = x * s, py = y * s, pw = w * s, ph = h * s;
        int r = Math.max(0, Math.min(radius * s, Math.min(pw, ph) / 2));
        if (r < 1) {
            c.fill(px, py, px + pw, py + ph, color);
        } else {
            c.fill(px + r, py, px + pw - r, py + ph, color);
            c.fill(px, py + r, px + r, py + ph - r, color);
            c.fill(px + pw - r, py + r, px + pw, py + ph - r, color);
            // The corner sprite is a 96px circle; each quarter is 48px and scaled to r pixels.
            float k = r / 48f;
            int tex = Math.round(96 * k);
            float half = 48 * k;
            corner(c, px, py, 0f, 0f, r, tex, color);
            corner(c, px + pw - r, py, half, 0f, r, tex, color);
            corner(c, px, py + ph - r, 0f, half, r, tex, color);
            corner(c, px + pw - r, py + ph - r, half, half, r, tex, color);
        }
        c.getMatrices().popMatrix();
    }

    private static void corner(DrawContext c, int x, int y, float u, float v, int r, int tex, int color) {
        c.drawTexture(RenderPipelines.GUI_TEXTURED, CORNER, x, y, u, v, r, r, tex, tex, color);
    }

    public static void toggle(DrawContext c, int x, int y, float t) {
        round(c, x, y, 20, 10, 5, Theme.mix(0xFF352A48, Theme.PURPLE, t));
        round(c, x + 1 + Math.round(10 * t), y + 1, 8, 8, 4, Theme.TEXT);
    }

    /** Logo plus name, used as the brand mark around the client. */
    public static void brand(DrawContext c, int x, int y) {
        round(c, x, y, width("dragonclient") + 25, 18, 9, 0xC0120920);
        Theme.logo(c, x + 2, y + 1, 16);
        text(c, "dragonclient", x + 20, y + 5, Theme.LIGHT);
    }
}
