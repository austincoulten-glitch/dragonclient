package local.dragonclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class QuitScreen extends Screen {
    private final Screen parent;

    public QuitScreen(Screen parent) {
        super(Text.literal("Quit"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Quit game"), b -> client.scheduleStop())
                .dimensions(width / 2 - 104, height / 2 + 30, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Stay"), b -> close())
                .dimensions(width / 2 + 4, height / 2 + 30, 100, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        Theme.scene(context, width, height, mouseX, mouseY);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        Theme.frame(context, width / 2 - 120, height / 2 - 70, 240, 134);
        Theme.logo(context, width / 2 - 28, height / 2 - 64 + Math.round(Theme.wave(400.0, 0) * 2), 56);
        context.drawCenteredTextWithShadow(textRenderer, "Leaving the nest already?", width / 2, height / 2 + 8,
                Theme.TEXT);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
