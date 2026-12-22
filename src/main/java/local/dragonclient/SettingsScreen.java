package local.dragonclient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** One themed settings page, used by every module that has options. */
public class SettingsScreen extends Screen {
    private record Slider(String label, String key, float min, float max, float step) {}

    private static final int[] COLORS = {
            0xFFC478FF, 0xFFFFFFFF, 0xFF78FFBE, 0xFFFF5A78, 0xFFFFD24A, 0xFF5AC8FF};

    private final Screen parent;
    private final String page;
    private final List<Slider> sliders = new ArrayList<>();
    private final List<String> switches = new ArrayList<>();
    private long opened = -1;
    private int dragging = -1;
    private int x, y, w, h;

    public SettingsScreen(Screen parent, String page) {
        super(Text.literal(page));
        this.parent = parent;
        this.page = page;
        switch (page) {
            case "Zoom" -> sliders.add(new Slider("Zoom strength", "zoom.factor", 1.5f, 10f, 0.5f));
            case "Time changer" -> sliders.add(new Slider("Time (6000 is noon)", "time.value", 0f, 23000f, 500f));
            case "Swing speed" -> sliders.add(new Slider("Swing ticks (lower is faster)", "swing.ticks", 1f, 20f, 1f));
            case "Viewmodel" -> {
                sliders.add(new Slider("Left / right", "viewmodel.x", -1f, 1f, 0.05f));
                sliders.add(new Slider("Down / up", "viewmodel.y", -1f, 1f, 0.05f));
                sliders.add(new Slider("Near / far", "viewmodel.z", -1f, 1f, 0.05f));
                sliders.add(new Slider("Size", "viewmodel.scale", 0.3f, 1.5f, 0.05f));
            }
            case "Crosshair" -> sliders.add(new Slider("Size", "crosshair.size", 1f, 12f, 1f));
            default -> switches.addAll(List.of("Animations", "Embers", "Intro", "Home screen", "Theme menus"));
        }
    }

    @Override
    protected void init() {
        w = Math.min(280, width - 20);
        h = Math.min(220, height - 20);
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
        int slide = (int) ((1f - Theme.ease(opened, 300f)) * 60);
        Theme.frame(context, x + slide, y, w, h);
        Theme.logo(context, x + slide + 6, y + 4, 28);
        context.drawTextWithShadow(textRenderer, page, x + slide + 40, y + 14, Theme.LIGHT);

        for (int i = 0; i < sliders.size(); i++) {
            Slider s = sliders.get(i);
            int ry = y + 40 + i * 30;
            float value = Config.num(s.key(), s.min());
            float t = Math.max(0f, Math.min(1f, (value - s.min()) / (s.max() - s.min())));
            String shown = String.format(Locale.ROOT, s.step() < 1 ? "%.2f" : "%.0f", value);
            context.drawTextWithShadow(textRenderer, s.label() + ": " + shown, x + slide + 16, ry, Theme.TEXT);
            context.fill(x + slide + 16, ry + 13, x + slide + w - 16, ry + 17, Theme.ROW_HOVER);
            int kx = x + slide + 16 + (int) ((w - 32) * t);
            context.fill(x + slide + 16, ry + 13, kx, ry + 17, Theme.PURPLE);
            context.fill(kx - 3, ry + 10, kx + 3, ry + 20, Theme.LIGHT);
        }

        for (int i = 0; i < switches.size(); i++) {
            String name = switches.get(i);
            int ry = y + 40 + i * 30;
            boolean on = Config.on(name);
            context.fill(x + slide + 16, ry, x + slide + w - 16, ry + 22, Theme.ROW);
            context.drawTextWithShadow(textRenderer, name, x + slide + 24, ry + 7, Theme.TEXT);
            context.drawTextWithShadow(textRenderer, on ? "ON" : "OFF", x + slide + w - 42, ry + 7,
                    on ? Theme.LIGHT : Theme.MUTED);
        }

        if (page.equals("Crosshair")) {
            context.drawTextWithShadow(textRenderer, "Color", x + slide + 16, y + 76, Theme.TEXT);
            int selected = Config.color("crosshair.color", COLORS[0]);
            for (int i = 0; i < COLORS.length; i++) {
                int sx = x + slide + 16 + i * 24;
                if (COLORS[i] == selected) context.fill(sx - 2, y + 88, sx + 20, y + 110, Theme.TEXT);
                context.fill(sx, y + 90, sx + 18, y + 108, COLORS[i]);
            }
        }

        context.drawCenteredTextWithShadow(textRenderer, "< Back", width / 2 + slide, y + h - 16,
                overBack(mouseX, mouseY) ? Theme.TEXT : Theme.PURPLE);
    }

    private boolean overBack(double mx, double my) {
        return Math.abs(mx - width / 2.0) < 30 && my >= y + h - 20 && my < y + h - 4;
    }

    private void drag(double mouseX) {
        Slider s = sliders.get(dragging);
        float t = (float) Math.max(0, Math.min(1, (mouseX - x - 16) / (w - 32)));
        float value = s.min() + Math.round(t * (s.max() - s.min()) / s.step()) * s.step();
        Config.set(s.key(), String.format(Locale.ROOT, "%.2f", value));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if (overBack(mouseX, mouseY)) {
            close();
            return true;
        }
        if (mouseX < x + 12 || mouseX > x + w - 12) return false;
        for (int i = 0; i < sliders.size(); i++) {
            int ry = y + 40 + i * 30;
            if (mouseY >= ry + 8 && mouseY < ry + 22) {
                dragging = i;
                drag(mouseX);
                return true;
            }
        }
        for (int i = 0; i < switches.size(); i++) {
            int ry = y + 40 + i * 30;
            if (mouseY >= ry && mouseY < ry + 22) {
                Config.toggle(switches.get(i));
                return true;
            }
        }
        if (page.equals("Crosshair") && mouseY >= y + 90 && mouseY < y + 108) {
            int i = (int) ((mouseX - x - 16) / 24);
            if (i >= 0 && i < COLORS.length) {
                Config.set("crosshair.color", String.format("%08X", COLORS[i]));
                Config.save();
                return true;
            }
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
