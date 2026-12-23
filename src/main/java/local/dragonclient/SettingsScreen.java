package local.dragonclient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** One clean settings page: sliders, choices, switches and color dots. */
public class SettingsScreen extends Screen {
    private enum Kind { SLIDER, CHOICE, SWITCH, COLOR }

    private record Row(Kind kind, String label, String key, float min, float max, float step, String[] choices) {}

    private static final int[] COLORS = {
            0xFFC478FF, 0xFFFFFFFF, 0xFF78FFBE, 0xFFFF5A78, 0xFFFFD24A, 0xFF5AC8FF};
    private static final int[] SKY = {0xFF2A1048, 0xFF0A1A3A, 0xFF5A1E7A, 0xFF7A2244, 0xFF0F4A4A, 0xFF111111};
    private static final int ROW_H = 30;

    private static int[] palette(Row row) {
        return row.key().equals("sky.color") ? SKY : COLORS;
    }

    private final Screen parent;
    private final String page;
    private final List<Row> rows = new ArrayList<>();
    private long opened = -1;
    private int dragging = -1;
    private int x, y, w, h;

    public SettingsScreen(Screen parent, String page) {
        super(Text.literal(page));
        this.parent = parent;
        this.page = page;
        switch (page) {
            case "Zoom" -> slider("Zoom strength", "zoom.factor", 1.5f, 10f, 0.5f);
            case "Time changer" -> slider("Time of day", "time.value", 0f, 23000f, 500f);
            case "Swing speed" -> slider("Swing length (lower is faster)", "swing.ticks", 1f, 20f, 1f);
            case "Viewmodel" -> {
                slider("Left / right", "viewmodel.x", -1f, 1f, 0.05f);
                slider("Down / up", "viewmodel.y", -1f, 1f, 0.05f);
                slider("Near / far", "viewmodel.z", -1f, 1f, 0.05f);
                slider("Size", "viewmodel.scale", 0.3f, 1.5f, 0.05f);
            }
            case "Crosshair" -> {
                slider("Size", "crosshair.size", 1f, 12f, 1f);
                slider("Center gap", "crosshair.gap", 0f, 6f, 1f);
                color("Color", "crosshair.color");
            }
            case "Jump circles" -> {
                rows.add(new Row(Kind.CHOICE, "Design", "circle.style", 0, 2, 1,
                        new String[] {"Dragon logo", "Ring", "Rune"}));
                slider("Size", "circle.size", 0.5f, 3f, 0.1f);
                slider("Seconds on screen", "circle.seconds", 0.4f, 3f, 0.1f);
                color("Accent color", "accent");
            }
            case "Block outline" -> {
                slider("Thickness", "outline.width", 1f, 6f, 1f);
                color("Accent color", "accent");
            }
            case "Dragon hat" -> slider("Hat size", "hat.size", 0.6f, 1.4f, 0.05f);
            case "Custom sky" -> color("Sky color", "sky.color");
            case "Auras" -> slider("Sparks in the ring", "aura.count", 1f, 6f, 1f);
            case "Hit effects" -> slider("Sparks per hit", "hit.count", 4f, 60f, 2f);
            case "Particles" -> slider("Extra crit particles", "particles.count", 2f, 40f, 2f);
            default -> {
                color("Accent color", "accent");
                for (String name : new String[] {"Watermark", "Animations", "Embers", "Intro", "Home screen",
                        "Theme menus"}) {
                    rows.add(new Row(Kind.SWITCH, name, name, 0, 1, 1, null));
                }
            }
        }
    }

    private void slider(String label, String key, float min, float max, float step) {
        rows.add(new Row(Kind.SLIDER, label, key, min, max, step, null));
    }

    private void color(String label, String key) {
        rows.add(new Row(Kind.COLOR, label, key, 0, 0, 1, null));
    }

    private int rowHeight() {
        return Math.min(ROW_H, (h - 70) / Math.max(1, rows.size()));
    }

    private int rowY(int i) {
        return y + 42 + i * rowHeight();
    }

    @Override
    protected void init() {
        w = Math.min(280, width - 20);
        h = Math.min(rows.size() * ROW_H + 72, height - 10);
        x = (width - w) / 2;
        y = (height - h) / 2;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        Theme.scene(context, width, height, mouseX, mouseY);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (opened < 0) opened = Theme.now();
        super.render(context, mouseX, mouseY, delta);
        context.getMatrices().pushMatrix();
        context.getMatrices().translate((1f - Theme.ease(opened, 300f)) * 50, 0);
        Theme.frame(context, x, y, w, h);
        Theme.logo(context, x + 10, y + 8, 24);
        UI.text(context, page, x + 40, y + 12, Theme.TEXT);
        UI.text(context, "dragonclient", x + 40, y + 24, Theme.MUTED);

        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int ry = rowY(i);
            int rh = rowHeight();
            UI.round(context, x + 8, ry, w - 16, rh - 3, 6, Theme.ROW);
            switch (row.kind()) {
                case SLIDER -> {
                    float value = Config.num(row.key(), row.min());
                    float t = Math.max(0f, Math.min(1f, (value - row.min()) / (row.max() - row.min())));
                    String shown = String.format(Locale.ROOT, row.step() < 1 ? "%.2f" : "%.0f", value);
                    UI.text(context, row.label(), x + 16, ry + 4, Theme.TEXT);
                    UI.text(context, shown, x + w - 16 - UI.width(shown), ry + 4, Theme.LIGHT);
                    int track = w - 40;
                    int bar = ry + rh - 10;
                    UI.round(context, x + 20, bar, track, 3, 2, Theme.ROW_HOVER);
                    UI.round(context, x + 20, bar, Math.max(3, (int) (track * t)), 3, 2, Theme.PURPLE);
                    UI.round(context, x + 16 + (int) (track * t), bar - 3, 9, 9, 5, Theme.TEXT);
                }
                case CHOICE -> {
                    int pick = Math.max(0, Math.min(row.choices().length - 1, (int) Config.num(row.key(), 0)));
                    UI.text(context, row.label(), x + 16, ry + rh / 2 - 5, Theme.TEXT);
                    String shown = "\u2039  " + row.choices()[pick] + "  \u203a";
                    UI.text(context, shown, x + w - 16 - UI.width(shown), ry + rh / 2 - 5, Theme.LIGHT);
                }
                case SWITCH -> {
                    UI.text(context, row.label(), x + 16, ry + rh / 2 - 5, Theme.TEXT);
                    UI.toggle(context, x + w - 36, ry + rh / 2 - 6, Config.on(row.key()) ? 1f : 0f);
                }
                case COLOR -> {
                    UI.text(context, row.label(), x + 16, ry + rh / 2 - 5, Theme.TEXT);
                    int[] colors = palette(row);
                    int selected = Config.color(row.key(), colors[0]);
                    for (int c = 0; c < colors.length; c++) {
                        int cx = x + w - 16 - (colors.length - c) * 17;
                        int cy = ry + rh / 2 - 8;
                        if (colors[c] == selected) UI.round(context, cx, cy, 15, 15, 8, Theme.TEXT);
                        UI.round(context, cx + 2, cy + 2, 11, 11, 6, colors[c]);
                    }
                }
            }
        }
        UI.centered(context, "\u2039 Back", width / 2, y + h - 17,
                overBack(mouseX, mouseY) ? Theme.TEXT : Theme.LIGHT);
        context.getMatrices().popMatrix();
    }

    private boolean overBack(double mx, double my) {
        return Math.abs(mx - width / 2.0) < 30 && my >= y + h - 22 && my < y + h - 4;
    }

    private void drag(double mouseX) {
        Row row = rows.get(dragging);
        float t = (float) Math.max(0, Math.min(1, (mouseX - x - 20) / (w - 40)));
        float value = row.min() + Math.round(t * (row.max() - row.min()) / row.step()) * row.step();
        Config.set(row.key(), String.format(Locale.ROOT, "%.2f", value));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();
        if (overBack(mx, my)) {
            close();
            return true;
        }
        if (mx < x + 8 || mx > x + w - 8) return false;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            if (my < rowY(i) || my >= rowY(i) + rowHeight() - 3) continue;
            switch (row.kind()) {
                case SLIDER -> {
                    dragging = i;
                    drag(mx);
                }
                case CHOICE -> Config.set(row.key(),
                        String.valueOf(((int) Config.num(row.key(), 0) + 1) % row.choices().length));
                case SWITCH -> Config.toggle(row.key());
                case COLOR -> {
                    int[] colors = palette(row);
                    for (int c = 0; c < colors.length; c++) {
                        int cx = x + w - 16 - (colors.length - c) * 17;
                        if (mx >= cx && mx < cx + 17) Config.set(row.key(), String.format("%08X", colors[c]));
                    }
                }
            }
            Config.save();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging < 0) return false;
        drag(click.x());
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = -1;
        Config.save();
        return true;
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
