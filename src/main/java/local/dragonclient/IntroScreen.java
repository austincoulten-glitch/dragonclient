package local.dragonclient;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Animated loading screen shown once, just before the title screen. */
public class IntroScreen extends Screen {
    private static final float LENGTH = 3200f;
    private final Screen next;
    private long opened = -1;

    public IntroScreen(Screen next) {
        super(Text.literal("dragonclient"));
        this.next = next;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, width, height, 0xFF05020A, 0xFF220A3A);
        Theme.scene(context, width, height, width / 2, height / 2);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (opened < 0) opened = Theme.now();
        super.render(context, mouseX, mouseY, delta);
        long elapsed = Theme.now() - opened;

        int size = (int) (40 + 56 * Theme.ease(opened, 900f));
        int bob = (int) (Math.sin(elapsed / 250.0) * 3);
        int cx = width / 2;
        int cy = height / 2 - 20;
        Theme.logo(context, cx - size / 2, cy - size / 2 + bob, size);

        // Title types itself in, one letter at a time.
        String name = "dragonclient";
        int letters = (int) Math.min(name.length(), Math.max(0, (elapsed - 500) / 80));
        context.drawCenteredTextWithShadow(textRenderer, name.substring(0, letters), cx, cy + 58, Theme.LIGHT);

        float progress = Math.min(1f, elapsed / LENGTH);
        context.fill(cx - 81, cy + 75, cx + 81, cy + 81, Theme.PURPLE);
        context.fill(cx - 80, cy + 76, cx + 80, cy + 80, 0xFF12081E);
        context.fill(cx - 80, cy + 76, cx - 80 + (int) (160 * progress), cy + 80, Theme.LIGHT);
        context.drawCenteredTextWithShadow(textRenderer, "Click to skip", cx, height - 16, Theme.MUTED);

        if (elapsed >= LENGTH) close();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        close();
        return true;
    }

    @Override
    public void close() {
        client.setScreen(next);
    }
}
