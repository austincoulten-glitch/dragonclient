package local.dragonclient.mixin;

import local.dragonclient.FreeLook;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class LookMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true, require = 0)
    private void freeLook(double dx, double dy, CallbackInfo ci) {
        if ((Object) this == MinecraftClient.getInstance().player && FreeLook.active()) {
            FreeLook.yaw += (float) dx * 0.15f;
            FreeLook.pitch = Math.max(-90f, Math.min(90f, FreeLook.pitch + (float) dy * 0.15f));
            ci.cancel();
        }
    }
}
