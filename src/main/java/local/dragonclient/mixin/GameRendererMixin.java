package local.dragonclient.mixin;

import local.dragonclient.Config;
import local.dragonclient.DragonClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void zoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        if (changingFov && Config.on("Zoom") && DragonClient.zoomKey.isPressed()) {
            cir.setReturnValue(cir.getReturnValueF() / Math.max(1f, Config.num("zoom.factor", 4f)));
        }
    }

    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void noBob(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (Config.on("Steady camera")) ci.cancel();
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void noHurtTilt(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (Config.on("Steady camera")) ci.cancel();
    }
}
