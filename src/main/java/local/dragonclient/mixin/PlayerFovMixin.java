package local.dragonclient.mixin;

import local.dragonclient.Config;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class PlayerFovMixin {
    @Inject(method = "getFovMultiplier", at = @At("HEAD"), cancellable = true)
    private void staticFov(boolean firstPerson, float fovEffectScale, CallbackInfoReturnable<Float> cir) {
        if (Config.on("Static FOV")) cir.setReturnValue(1.0f);
    }
}
