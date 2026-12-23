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
            new Module("Dragon hat", "3D dragon head on you", "Style", true, "D"),
            new Module("China hat", "Cone hat on you", "Style", false, "^"),
            new Module("Auras", "Sparks circle you", "Style", true, "O"),
            new Module("Trails", "Trail while moving", "Style", false, "~"),
            new Module("Jump circles", "Dragon ring on jump", "Style", true, "J"),
            new Module("Ambient particles", "Floating lights", "World", false, "*"),
            new Module("Hit effects", "Sparks on hit", "Style", true, "X"),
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
            new Module("Block outline", "Glowing block edges", "World", true, ""),
            new Module("Clear glass", "Cleaner glass", "World", false, ""),
            new Module("Clear water", "See through water", "World", false, ""),
            new Module("Hide plants", "Hides grass and ferns", "World", false, ""),
            new Module("Custom totem", "dragonclient totem", "Style", false, ""),
            new Module("Knives", "Swords become knives", "Style", false, ""),
            new Module("Glint color", "Purple enchant shine", "Style", false, ""),
            new Module("Realistic capes", "Waving dragon cape", "Style", false, ""),
            new Module("Block animation", "Old-style sword block", "HUD", false, ""),
            new Module("Item and body glow", "Outline on yourself", "Style", false, ""),
            new Module("Particles", "Extra crits on hit", "Style", true, ""),
            new Module("3D menu", "Menus follow your mouse", "HUD", false, ""),
            new Module("No bedrock", "Hides bedrock blocks", "World", false, ""),
            new Module("Legacy visuals", "Old flat lighting", "World", false, ""),
            new Module("HD look", "Sharper blending and range", "World", false, ""),
            new Module("Smooth outline", "Soft glow on blocks", "Style", false, ""),
            new Module("Sky", "Dragon dusk sky", "World", false, ""),
            new Module("Custom sky", "Pick your sky color", "World", true, ""),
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

    public static List<String> allNames() {
        return MODULES.stream().map(Module::name).toList();
    }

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
    private int baseX, baseY;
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
        baseX = x = (width - w) / 2;
        baseY = y = (height - h) / 2;
        search = new TextFieldWidget(textRenderer, x + w - 119, y + 17, 104, 12, Text.literal("Search"));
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
        if (Config.on("3D menu")) {
            x = baseX + Math.round((width / 2f - mouseX) / width * 14);
            y = baseY + Math.round((height / 2f - mouseY) / height * 9);
        } else {
            x = baseX;
            y = baseY;
        }
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(0, rise);

        Theme.frame(context, x, y, w, h);
        Theme.logo(context, x + 8, y + 7 + Math.round(Theme.wave(400.0, 0)), 28);
        UI.text(context, "dragonclient", x + 42, y + 13, Theme.TEXT);
        UI.text(context, MODULES.stream().filter(m -> Config.on(m.name())).count() + " of " + MODULES.size()
                + " mods on", x + 42, y + 25, Theme.MUTED);
        UI.round(context, x + w - 128, y + 12, 120, 18, 9, search.isFocused() ? Theme.PURPLE : 0xFF2C1848);
        if (query.isEmpty() && !search.isFocused()) UI.text(context, "Search mods", x + w - 118, y + 17, Theme.MUTED);

        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 48 + i * 21;
            boolean selected = tab.equals(TABS[i]);
            if (selected) UI.round(context, x + 6, ty, SIDE - 10, 18, 9, Theme.PURPLE);
            UI.text(context, TABS[i], x + 16, ty + 5,
                    selected || tabAt(mouseX, mouseY) == i ? Theme.TEXT : Theme.MUTED);
        }
        UI.text(context, "Options", x + 16, y + h - 30, overOptions(mouseX, mouseY) ? Theme.TEXT : Theme.LIGHT);
        UI.text(context, "Close", x + 16, y + h - 15, overClose(mouseX, mouseY) ? Theme.TEXT : Theme.LIGHT);

        context.enableScissor(x + SIDE, y + 42, x + w, y + h - 4);
        List<Integer> shown = visible();
        int cw = cardWidth();
        for (int slot = 0; slot < shown.size(); slot++) {
            int i = shown.get(slot);
            Module m = MODULES.get(i);
            int cx = cardX(slot);
            int cy = cardY(slot) + (int) ((1f - Theme.ease(switched + Math.min(slot, 10) * 35L, 300f)) * 60);
            if (cy > y + h || cy + CARD_H < y + 40) continue;
            boolean over = cardAt(mouseX, mouseY) == slot;
            hover[i] += ((over ? 1f : 0f) - hover[i]) * step;
            knob[i] += ((Config.on(m.name()) ? 1f : 0f) - knob[i]) * step;
            UI.round(context, cx, cy, cw, CARD_H, 8,
                    Theme.mix(Theme.mix(0xFF2A1A40, 0xFF4A2A70, hover[i]), Theme.PURPLE, knob[i]));
            UI.round(context, cx + 1, cy + 1, cw - 2, CARD_H - 2, 7,
                    Theme.mix(0xFF1A0E2C, 0xFF2E1650, Math.max(hover[i], knob[i] * 0.6f)));
            UI.fitted(context, m.name(), cx + 8, cy + 6, cw - 38, Theme.TEXT);
            UI.fitted(context, m.about(), cx + 8, cy + 17, cw - 14, Theme.MUTED);
            UI.toggle(context, cx + cw - 26, cy + 5, knob[i]);
            if (m.settings()) {
                UI.text(context, "Settings \u203a", cx + 8, cy + 28,
                        overEdit(mouseX, mouseY, slot) ? Theme.TEXT : Theme.LIGHT);
            }
        }
        if (shown.isEmpty()) UI.centered(context, "Nothing matches", x + (w + SIDE) / 2, y + 90, Theme.MUTED);
        context.disableScissor();
        super.render(context, mouseX, mouseY, delta);
        context.getMatrices().popMatrix();
    }

    private int tabAt(double mx, double my) {
        if (mx < x + 4 || mx >= x + SIDE - 4) return -1;
        for (int i = 0; i < TABS.length; i++) {
            if (my >= y + 48 + i * 21 && my < y + 66 + i * 21) return i;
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
        return mx >= cardX(slot) && mx < cardX(slot) + 60 && my >= cardY(slot) + 26 && my < cardY(slot) + CARD_H;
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
