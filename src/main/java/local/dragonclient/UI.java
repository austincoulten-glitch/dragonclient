package local.dragonclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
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
        return Text.literal(s).setStyle(FONT);
    }

    public static int width(String s) {
        return font().getWidth(styled(s));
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

    /** Rounded rectangle drawn at real screen resolution so the corners stay smooth. */
    public static void round(DrawContext c, int x, int y, int w, int h, int radius, int color) {
        int s = Math.max(1, (int) MinecraftClient.getInstance().getWindow().getScaleFactor());
        c.getMatrices().pushMatrix();
        c.getMatrices().scale(1f / s, 1f / s);
        int px = x * s, py = y * s, pw = w * s, ph = h * s;
        int r = Math.max(0, Math.min(radius * s, Math.min(pw, ph) / 2));
        c.fill(px, py + r, px + pw, py + ph - r, color);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            double cut = r - Math.sqrt(r * r - dy * dy);
            int whole = (int) Math.ceil(cut);
            int soft = Theme.alpha(color, (color >>> 24) / 255f * (float) (whole - cut));
            for (int row : new int[] {py + i, py + ph - 1 - i}) {
                c.fill(px + whole, row, px + pw - whole, row + 1, color);
                if (whole > 0) {
                    c.fill(px + whole - 1, row, px + whole, row + 1, soft);
                    c.fill(px + pw - whole, row, px + pw - whole + 1, row + 1, soft);
                }
            }
        }
        c.getMatrices().popMatrix();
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
