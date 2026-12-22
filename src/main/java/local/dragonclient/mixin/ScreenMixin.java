package local.dragonclient.mixin;

import local.dragonclient.Config;
import local.dragonclient.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Gives Singleplayer, Multiplayer, Options and other menus the dragonclient sky. */
@Mixin(Screen.class)
public class ScreenMixin {
    @Shadow public int width;
    @Shadow public int height;

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void themed(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (MinecraftClient.getInstance().world != null || !Config.on("Theme menus")) return;
        Theme.scene(context, width, height, mouseX, mouseY);
        context.fill(0, 0, width, height, 0x50080410);
        Theme.logo(context, 6, 4, 26);
        ci.cancel();
    }
}
