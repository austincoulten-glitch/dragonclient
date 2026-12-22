package local.dragonclient.mixin;

import local.dragonclient.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void custom(DrawContext context, RenderTickCounter counter, CallbackInfo ci) {
        if (!Config.on("Crosshair")) return;
        ci.cancel();
        if (!MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) return;
        int x = context.getScaledWindowWidth() / 2;
        int y = context.getScaledWindowHeight() / 2;
        int size = (int) Config.num("crosshair.size", 4f);
        int color = Config.color("crosshair.color", 0xFF00FF00);
        context.fill(x - size, y, x + size + 1, y + 1, color);
        context.fill(x, y - size, x + 1, y + size + 1, color);
    }
}
