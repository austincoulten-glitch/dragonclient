package local.dragonclient.mixin;

import local.dragonclient.Config;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ProjectionMixin {
    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"), require = 0)
    private void stretch(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (Config.on("Stretched resolution")) cir.getReturnValue().scaleLocal(1.33f, 1f, 1f);
    }
}
