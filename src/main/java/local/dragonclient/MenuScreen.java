package local.dragonclient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private record Module(String name, String about, String category, boolean settings, String glyph) {}

    private static final List<Module> MODULES = List.of(
            new Module("Dragon hat", "3D dragon head on you", "Style", false, "D"),
            new Module("China hat", "Cone hat on you", "Style", false, "^"),
            new Module("Auras", "Sparks circle you", "Style", false, "O"),
            new Module("Trails", "Trail while moving", "Style", false, "~"),
            new Module("Jump & land", "Puffs when you jump", "Style", false, "J"),
            new Module("Ambient particles", "Floating lights", "World", false, "*"),
            new Module("Hit effects", "Sparks on hit", "Style", false, "X"),
            new Module("Kill effects", "Burst on kill", "Style", false, "K"),
            new Module("Target", "Health of your target", "HUD", false, "T"),
            new Module("Light levels", "Light where you stand", "HUD", false, "L"),
            new Module("Clouds", "Hide the clouds", "World", false, "C"),
            new Module("Borderless fullscreen", "Fullscreen window", "HUD", false, "B"),
            new Module("No hand dip", "Items stay raised", "HUD", false, "N"),
            new Module("Death animations", "Flames when mobs die", "World", false, "D"),
            new Module("Explosions", "Extra blast sparks", "World", false, "!"),
            new Module("Sword on your hip", "Wear a sword", "Style", false, "/"),
            new Module("Viewmodel effects", "Floating held items", "Style", false, "V"),
            new Module("Nametags", "See your own name", "HUD", false, "N"),
            new Module("Your name", "Name on screen", "HUD", false, "Y"),
            new Module("Hand sway", "Keeps your hand still", "HUD", false, "H"),
            new Module("Free look", "Hold Left Alt", "Camera", false, "F"),
            new Module("Stretched resolution", "Wider stretched view", "Camera", false, "S"),
            new Module("Menu blur", "Turns off menu blur", "HUD", false, "M"),
            new Module("Lower detail", "Fewer effects, more FPS", "World", false, "L"),
            new Module("Sound filters", "Mutes weather, ambience", "World", false, "Q"),
            new Module("Zoom", "Hold C to zoom in", "Camera", true, "Z"),
            new Module("Fullbright", "See in the dark", "World", false, "\u2600"),
            new Module("Time changer", "Pick the time of day", "World", true, "\u231A"),
            new Module("Crosshair", "Your own crosshair", "HUD", true, "+"),
            new Module("Viewmodel", "Move held items", "HUD", true, "\u2694"),
            new Module("Swing speed", "Change arm swing", "HUD", true, "\u26A1"),
            new Module("Static FOV", "No speed zooming", "Camera", false, "F"),
            new Module("Steady camera", "No bobbing or tilt", "Camera", false, "\u2693"),
            new Module("Fog", "Removes distance fog", "World", false, "\u2601"),
            new Module("No water effects", "Clear underwater view", "World", false, "\u2248"),
            new Module("Chunk borders", "Show chunk edges", "World", false, "#"));

    private static final String[] TABS = {"All", "Style", "Camera", "World", "HUD"};
    private static final int CARD_H = 40;
    private static final int SIDE = 72;

    private final Screen parent;
    private final float[] hover = new float[MODULES.size()];
    private final float[] knob = new float[MODULES.size()];
    private String tab = "All";
    private String query = "";
    private TextFieldWidget search;
    private long opened = -1;
    private long switched;
    private long lastFrame;
    private float scroll;
    private float scrollTarget;
    private int x, y, w, h;

    public MenuScreen(Screen parent) {
        super(Text.literal("dragonclient"));
        this.parent = parent;
        for (int i = 0; i < knob.length; i++) knob[i] = Config.on(MODULES.get(i).name()) ? 1f : 0f;
    }

    @Override
    protected void init() {
        w = Math.min(380, width - 16);
        h = Math.min(236, height - 16);
        x = (width - w) / 2;
        y = (height - h) / 2;
        search = new TextFieldWidget(textRenderer, x + w - 122, y + 16, 110, 12, Text.literal("Search"));
        search.setDrawsBackground(false);
        search.setText(query);
        search.setChangedListener(value -> {
            query = value;
            scroll = scrollTarget = 0;
        });
        addDrawableChild(search);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        Theme.scene(context, width, height, mouseX, mouseY);
    }

    private List<Integer> visible() {
        List<Integer> out = new ArrayList<>();
        String q = query.toLowerCase(Locale.ROOT);
        for (int i = 0; i < MODULES.size(); i++) {
            Module m = MODULES.get(i);
            if (!tab.equals("All") && !tab.equals(m.category())) continue;
            if (m.name().toLowerCase(Locale.ROOT).contains(q)) out.add(i);
        }
        return out;
    }

    private int cardWidth() {
        return (w - SIDE - 18) / 2;
    }

    private int cardX(int slot) {
        return x + SIDE + 6 + (slot % 2) * (cardWidth() + 6);
    }

    private int cardY(int slot) {
        return y + 44 + (slot / 2) * (CARD_H + 5) - (int) scroll;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (opened < 0) opened = switched = lastFrame = Theme.now();
        float step = Config.on("Animations") ? Math.min(1f, (Theme.now() - lastFrame) / 80f) : 1f;
        lastFrame = Theme.now();
        scroll += (scrollTarget - scroll) * step;
        int rise = (int) ((1f - Theme.ease(opened, 350f)) * 30);
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(0, rise);

        Theme.frame(context, x, y, w, h);
        Theme.logo(context, x + 6, y + 4 + Math.round(Theme.wave(400.0, 0) * 2), 34);
        Theme.title(context, "dragonclient", x + 100, y + 14, 1.5f);
        context.fill(x + w - 128, y + 12, x + w - 8, y + 30, search.isFocused() ? Theme.LIGHT : 0xFF4A2478);
        context.fill(x + w - 127, y + 13, x + w - 9, y + 29, 0xFF1A0C2C);
        if (query.isEmpty() && !search.isFocused()) {
            context.drawTextWithShadow(textRenderer, "Search...", x + w - 122, y + 16, Theme.MUTED);
        }

        context.fill(x, y + 42, x + SIDE, y + h, 0x60000000);
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 48 + i * 22;
            boolean selected = tab.equals(TABS[i]);
            if (selected) {
                context.fill(x + 4, ty, x + SIDE - 4, ty + 18, Theme.ROW_HOVER);
                context.fill(x + 4, ty, x + 6, ty + 18, Theme.LIGHT);
            }
            context.drawTextWithShadow(textRenderer, TABS[i], x + 14, ty + 5,
                    selected || tabAt(mouseX, mouseY) == i ? Theme.TEXT : Theme.MUTED);
        }
        context.drawTextWithShadow(textRenderer, "Options", x + 14, y + h - 30,
                overOptions(mouseX, mouseY) ? Theme.TEXT : Theme.PURPLE);
        context.drawTextWithShadow(textRenderer, "Close", x + 14, y + h - 15,
                overClose(mouseX, mouseY) ? Theme.TEXT : Theme.PURPLE);

        context.enableScissor(x + SIDE, y + 42, x + w, y + h - 3);
        List<Integer> shown = visible();
        int cw = cardWidth();
        for (int slot = 0; slot < shown.size(); slot++) {
            int i = shown.get(slot);
            Module m = MODULES.get(i);
            float in = Theme.ease(switched + slot * 35L, 300f);
            int cx = cardX(slot);
            int cy = cardY(slot) + (int) ((1f - in) * 60);
            boolean over = cardAt(mouseX, mouseY) == slot;
            boolean on = Config.on(m.name());
            hover[i] += ((over ? 1f : 0f) - hover[i]) * step;
            knob[i] += ((on ? 1f : 0f) - knob[i]) * step;

            int edge = Theme.mix(Theme.mix(0xFF341A54, Theme.PURPLE, hover[i]), Theme.LIGHT, knob[i]);
            context.fill(cx, cy, cx + cw, cy + CARD_H, edge);
            context.fill(cx + 1, cy + 1, cx + cw - 1, cy + CARD_H - 1,
                    Theme.mix(0xFF1D0F30, 0xFF35185A, Math.max(hover[i], knob[i] * 0.7f)));
            context.fill(cx + 5, cy + 6, cx + 23, cy + 24, Theme.mix(0xFF0F0719, Theme.PURPLE, knob[i]));
            context.drawCenteredTextWithShadow(textRenderer, m.glyph(), cx + 14, cy + 11, Theme.TEXT);
            context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(m.name(), cw - 32), cx + 28, cy + 7,
                    Theme.TEXT);
            context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(m.about(), cw - 32), cx + 28, cy + 17,
                    Theme.MUTED);

            int tx = cx + cw - 28;
            context.fill(tx, cy + 28, tx + 22, cy + 36, Theme.mix(0xFF3A3048, Theme.PURPLE, knob[i]));
            int kx = tx + 1 + (int) (12 * knob[i]);
            context.fill(kx, cy + 29, kx + 8, cy + 35, Theme.TEXT);
            if (m.settings()) {
                context.drawTextWithShadow(textRenderer, "\u2699 edit", cx + 6, cy + 28,
                        overEdit(mouseX, mouseY, slot) ? Theme.TEXT : Theme.LIGHT);
            }
        }
        if (shown.isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer, "Nothing matches", x + (w + SIDE) / 2, y + 90,
                    Theme.MUTED);
        }
        context.disableScissor();
        super.render(context, mouseX, mouseY, delta);
        context.getMatrices().popMatrix();
    }

    private int tabAt(double mx, double my) {
        if (mx < x + 4 || mx >= x + SIDE - 4) return -1;
        for (int i = 0; i < TABS.length; i++) {
            if (my >= y + 48 + i * 22 && my < y + 66 + i * 22) return i;
        }
        return -1;
    }

    private boolean overOptions(double mx, double my) {
        return mx >= x + 8 && mx < x + SIDE && my >= y + h - 33 && my < y + h - 20;
    }

    private boolean overClose(double mx, double my) {
        return mx >= x + 8 && mx < x + SIDE && my >= y + h - 18 && my < y + h - 4;
    }

    private int cardAt(double mx, double my) {
        if (my < y + 42 || my >= y + h - 3) return -1;
        int count = visible().size();
        for (int slot = 0; slot < count; slot++) {
            if (mx >= cardX(slot) && mx < cardX(slot) + cardWidth() && my >= cardY(slot) && my < cardY(slot) + CARD_H) {
                return slot;
            }
        }
        return -1;
    }

    private boolean overEdit(double mx, double my, int slot) {
        return mx >= cardX(slot) && mx < cardX(slot) + 44 && my >= cardY(slot) + 26 && my < cardY(slot) + CARD_H;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();
        int t = tabAt(mx, my);
        if (t >= 0) {
            tab = TABS[t];
            switched = Theme.now();
            scroll = scrollTarget = 0;
            return true;
        }
        if (overOptions(mx, my)) {
            client.setScreen(new SettingsScreen(this, "Client options"));
            return true;
        }
        if (overClose(mx, my)) {
            close();
            return true;
        }
        int slot = cardAt(mx, my);
        if (slot >= 0) {
            Module m = MODULES.get(visible().get(slot));
            if (m.settings() && (click.button() == 1 || overEdit(mx, my, slot))) {
                client.setScreen(new SettingsScreen(this, m.name()));
            } else {
                Config.toggle(m.name());
            }
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        int rows = (visible().size() + 1) / 2;
        float max = Math.max(0, rows * (CARD_H + 5) - (h - 48));
        scrollTarget = Math.max(0, Math.min(max, scrollTarget - (float) vertical * 30));
        return true;
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
