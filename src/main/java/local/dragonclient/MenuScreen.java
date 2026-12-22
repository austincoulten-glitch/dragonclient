package local.dragonclient;

import java.util.List;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private record Module(String name, String about, boolean settings) {}

    private static final List<Module> MODULES = List.of(
            new Module("Zoom", "Hold C to zoom in", true),
            new Module("Fullbright", "See clearly in the dark", false),
            new Module("Time changer", "Pick your time of day", true),
            new Module("Crosshair", "Your own crosshair", true),
            new Module("Viewmodel", "Move and resize held items", true),
            new Module("Swing speed", "Change how fast your arm swings", true),
            new Module("Static FOV", "Stop speed effects zooming", false),
            new Module("Steady camera", "No view bobbing or hurt tilt", false),
            new Module("Fog", "Remove distance fog", false),
            new Module("No water effects", "Clear view underwater", false),
            new Module("Chunk borders", "Show chunk edges", false));

    private static final int ROW_H = 26;
    private final float[] hover = new float[MODULES.size()];
    private final float[] knob = new float[MODULES.size()];
    private long opened = -1;
    private long lastFrame;
    private float scroll;
    private float scrollTarget;
    private int x, y, w, h;

    public MenuScreen() {
        super(Text.literal("dragonclient"));
        for (int i = 0; i < knob.length; i++) knob[i] = Config.on(MODULES.get(i).name()) ? 1f : 0f;
    }

    @Override
    protected void init() {
        w = Math.min(320, width - 20);
        h = Math.min(230, height - 20);
        x = (width - w) / 2;
        y = (height - h) / 2;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        Theme.background(context, width, height);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (opened < 0) opened = lastFrame = Theme.now();
        super.render(context, mouseX, mouseY, delta);
        float step = Config.on("Animations") ? Math.min(1f, (Theme.now() - lastFrame) / 80f) : 1f;
        lastFrame = Theme.now();
        scroll += (scrollTarget - scroll) * step;

        int top = y + (int) ((1f - Theme.ease(opened, 350f)) * 40);
        Theme.frame(context, x, top, w, h);
        int bob = Config.on("Animations") ? (int) (Math.sin(Theme.now() / 400.0) * 2) : 0;
        Theme.logo(context, x + 6, top + 4 + bob, 32);
        context.drawTextWithShadow(textRenderer, "dragonclient", x + 44, top + 11, Theme.LIGHT);
        context.drawTextWithShadow(textRenderer, "v0.3.0", x + 44, top + 23, Theme.MUTED);
        context.drawTextWithShadow(textRenderer, "Options", x + w - 48, top + 16,
                inOptions(mouseX, mouseY) ? Theme.TEXT : Theme.PURPLE);

        context.enableScissor(x, top + 40, x + w, top + h - 4);
        for (int i = 0; i < MODULES.size(); i++) {
            Module module = MODULES.get(i);
            float in = Theme.ease(opened + i * 40L, 300f);
            int rx = x + 8 + (int) ((1f - in) * w);
            int ry = top + 42 + i * ROW_H - (int) scroll;
            boolean over = row(mouseX, mouseY) == i;
            hover[i] += ((over ? 1f : 0f) - hover[i]) * step;
            knob[i] += ((Config.on(module.name()) ? 1f : 0f) - knob[i]) * step;

            context.fill(rx, ry, rx + w - 16, ry + ROW_H - 3, Theme.mix(Theme.ROW, Theme.ROW_HOVER, hover[i]));
            context.fill(rx, ry, rx + 2 + (int) (3 * hover[i]), ry + ROW_H - 3, Theme.PURPLE);
            context.drawTextWithShadow(textRenderer, module.name(), rx + 11, ry + 3, Theme.TEXT);
            context.drawTextWithShadow(textRenderer, module.about(), rx + 11, ry + 13, Theme.MUTED);

            int tx = rx + w - 46;
            context.fill(tx, ry + 7, tx + 24, ry + 17, Theme.mix(0xFF3A3048, Theme.PURPLE, knob[i]));
            int kx = tx + 1 + (int) (14 * knob[i]);
            context.fill(kx, ry + 8, kx + 8, ry + 16, Theme.TEXT);
            if (module.settings()) {
                context.drawTextWithShadow(textRenderer, "\u2699", tx - 16, ry + 8, Theme.LIGHT);
            }
        }
        context.disableScissor();
    }

    private boolean inOptions(double mx, double my) {
        return mx >= x + w - 52 && mx < x + w - 6 && my >= y + 12 && my < y + 28;
    }

    /** Index of the module row under the mouse, or -1. */
    private int row(double mx, double my) {
        if (mx < x + 8 || mx >= x + w - 8 || my < y + 42 || my >= y + h - 4) return -1;
        int i = (int) ((my - y - 42 + scroll) / ROW_H);
        return i >= 0 && i < MODULES.size() ? i : -1;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if (inOptions(mouseX, mouseY)) {
            client.setScreen(new SettingsScreen(this, "Client options"));
            return true;
        }
        int i = row(mouseX, mouseY);
        if (i < 0) return false;
        Module module = MODULES.get(i);
        boolean gear = mouseX >= x + w - 60 && mouseX < x + w - 40;
        if (module.settings() && (gear || button == 1)) {
            client.setScreen(new SettingsScreen(this, module.name()));
        } else {
            Config.toggle(module.name());
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        float max = Math.max(0, MODULES.size() * ROW_H - (h - 46));
        scrollTarget = Math.max(0, Math.min(max, scrollTarget - (float) vertical * ROW_H));
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
