package local.dragonclient;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

/** The dragonclient home screen, shown in place of the title screen. */
public class HomeScreen extends Screen {
    /** Set when the player asks for the normal title screen. */
    public static boolean classic;

    private static final String[] BUTTONS = {
            "Singleplayer", "Multiplayer", "dragonclient mods", "Options", "Quit game"};

    private final float[] hover = new float[BUTTONS.length];
    private final Toys toys = new Toys();
    private long opened = -1;
    private long lastFrame;

    public HomeScreen() {
        super(Text.literal("dragonclient"));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        Theme.scene(context, width, height, mouseX, mouseY);
    }

    private int logoSize() {
        return Math.max(40, Math.min(92, height - 190));
    }

    private int buttonTop(int i) {
        return logoSize() + 44 + i * Math.min(24, (height - logoSize() - 62) / BUTTONS.length);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (opened < 0) opened = lastFrame = Theme.now();
        float step = Math.min(1f, (Theme.now() - lastFrame) / 90f);
        lastFrame = Theme.now();
        int cx = width / 2;
        int size = logoSize();

        float grow = Theme.ease(opened, 700f);
        int drawn = (int) (size * (0.5f + 0.5f * grow));
        int ly = 6 + (size - drawn) / 2 + Math.round(Theme.wave(500.0, 0) * 3);
        Theme.glow(context, cx, ly + drawn / 2, drawn, Theme.LIGHT);
        orbit(context, cx, ly + drawn / 2, drawn, false);
        Theme.logo(context, cx - drawn / 2, ly, drawn);
        orbit(context, cx, ly + drawn / 2, drawn, true);
        Theme.title(context, "dragonclient", cx, size + 14, 2.6f);

        for (int i = 0; i < BUTTONS.length; i++) {
            float in = Theme.ease(opened + 150 + i * 90L, 450f);
            boolean over = buttonAt(mouseX, mouseY) == i;
            hover[i] += ((over ? 1f : 0f) - hover[i]) * step;
            int half = 80 + (int) (14 * hover[i]);
            int bx = cx + (int) ((1f - in) * (i % 2 == 0 ? -width : width));
            int by = buttonTop(i);
            UI.round(context, bx - half - 1, by - 1, half * 2 + 2, 22, 11,
                    Theme.mix(0xFF4A2478, Theme.LIGHT, hover[i]));
            UI.round(context, bx - half, by, half * 2, 20, 10, Theme.mix(0xFF231238, 0xFF4A2278, hover[i]));
            UI.centered(context, BUTTONS[i], bx, by + 6, Theme.TEXT);
        }

        UI.brand(context, 6, height - 24);
        UI.text(context, "v0.6.0", 6, 6, Theme.MUTED);
        String link = "Classic menu";
        UI.text(context, link, width - UI.width(link) - 6, height - 12,
                overClassic(mouseX, mouseY) ? Theme.TEXT : Theme.MUTED);
        super.render(context, mouseX, mouseY, delta);
        toys.render(context, width, height);
    }

    /** Sparks circling the logo, half behind it and half in front. */
    private void orbit(DrawContext context, int cx, int cy, int size, boolean front) {
        if (!Config.on("Animations")) return;
        for (int i = 0; i < 14; i++) {
            double a = Theme.now() / 900.0 + i * Math.PI * 2 / 14;
            if ((Math.sin(a) > 0) != front) continue;
            int x = cx + (int) (Math.cos(a) * size * 0.72);
            int y = cy + (int) (Math.sin(a) * size * 0.22) + size / 6;
            context.fill(x - 2, y - 2, x + 2, y + 2, Theme.alpha(Theme.LIGHT, 0.3f));
            context.fill(x - 1, y - 1, x + 1, y + 1, Theme.TEXT);
        }
    }

    private int buttonAt(double mx, double my) {
        if (Math.abs(mx - width / 2.0) > 80) return -1;
        for (int i = 0; i < BUTTONS.length; i++) {
            if (my >= buttonTop(i) && my < buttonTop(i) + 20) return i;
        }
        return -1;
    }

    private boolean overClassic(double mx, double my) {
        return mx >= width - UI.width("Classic menu") - 6 && my >= height - 14;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (overClassic(click.x(), click.y())) {
            classic = true;
            client.setScreen(new TitleScreen());
            return true;
        }
        switch (buttonAt(click.x(), click.y())) {
            case 0 -> client.setScreen(new SelectWorldScreen(this));
            case 1 -> client.setScreen(new MultiplayerScreen(this));
            case 2 -> client.setScreen(new MenuScreen(this));
            case 3 -> client.setScreen(new OptionsScreen(this, client.options));
            case 4 -> client.setScreen(new QuitScreen(this));
            default -> {
                double dx = click.x() - width / 2.0;
                double dy = click.y() - (6 + logoSize() / 2.0);
                toys.click(click.x(), click.y(), width, height, Math.hypot(dx, dy) < logoSize() / 2.0);
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
