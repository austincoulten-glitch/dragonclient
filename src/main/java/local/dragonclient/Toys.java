package local.dragonclient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

/** Clickable bits on the home screen: crystals that shatter, a logo that bursts, click ripples. */
public final class Toys {
    private record Spark(double x, double y, double vx, double vy, long born) {}
    private record Ripple(double x, double y, long born) {}

    private static final float[][] CRYSTALS = {{0.10f, 0.62f}, {0.91f, 0.28f}, {0.80f, 0.72f}, {0.17f, 0.24f}};
    private final long[] broken = new long[CRYSTALS.length];
    private final List<Spark> sparks = new ArrayList<>();
    private final List<Ripple> ripples = new ArrayList<>();

    private void burst(double x, double y, int count) {
        for (int i = 0; i < count; i++) {
            double a = Math.random() * Math.PI * 2;
            double v = 30 + Math.random() * 90;
            sparks.add(new Spark(x, y, Math.cos(a) * v, Math.sin(a) * v - 30, Theme.now()));
        }
    }

    public void click(double x, double y, int width, int height, boolean logo) {
        if (logo) {
            burst(x, y, 60);
            return;
        }
        for (int i = 0; i < CRYSTALS.length; i++) {
            if (broken[i] == 0 && Math.hypot(x - CRYSTALS[i][0] * width, y - CRYSTALS[i][1] * height) < 16) {
                broken[i] = Theme.now();
                burst(x, y, 34);
                return;
            }
        }
        ripples.add(new Ripple(x, y, Theme.now()));
        burst(x, y, 8);
    }

    public void render(DrawContext context, int width, int height) {
        long now = Theme.now();
        for (int i = 0; i < CRYSTALS.length; i++) {
            if (broken[i] != 0 && now - broken[i] > 5000) broken[i] = 0;
            if (broken[i] != 0) continue;
            int cx = (int) (CRYSTALS[i][0] * width);
            int cy = (int) (CRYSTALS[i][1] * height + Theme.wave(700.0, i * 2) * 5);
            Theme.glow(context, cx, cy, 26, Theme.LIGHT);
            for (int dy = -13; dy <= 13; dy++) {
                int half = (13 - Math.abs(dy)) / 2 + 1;
                context.fill(cx - half, cy + dy, cx, cy + dy + 1, 0xFFC488FA);
                context.fill(cx, cy + dy, cx + half, cy + dy + 1, 0xFF7A3CC0);
            }
        }
        ripples.removeIf(r -> now - r.born() > 500);
        for (Ripple r : ripples) {
            int size = 10 + (int) ((now - r.born()) / 12);
            int a = Math.max(0, 255 - (int) ((now - r.born()) / 2));
            Theme.glow(context, (int) r.x(), (int) r.y(), size, Theme.LIGHT);
            Theme.logo(context, (int) r.x() - 8, (int) r.y() - 8 - size / 4, a > 90 ? 16 : 10);
        }
        sparks.removeIf(p -> now - p.born() > 900);
        for (Spark p : sparks) {
            double t = (now - p.born()) / 1000.0;
            int x = (int) (p.x() + p.vx() * t);
            int y = (int) (p.y() + p.vy() * t + 90 * t * t);
            UI.round(context, x, y, 3, 3, 2, Theme.alpha(Theme.LIGHT, (float) (1 - t / 0.9)));
        }
    }
}
