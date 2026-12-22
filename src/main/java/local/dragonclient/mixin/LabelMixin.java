package local.dragonclient.mixin;

import local.dragonclient.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** "Nametags": shows your own nametag in third person. */
@Mixin(LivingEntityRenderer.class)
public class LabelMixin {
    @Inject(method = "hasLabel(Lnet/minecraft/entity/LivingEntity;D)Z", at = @At("HEAD"), cancellable = true,
            require = 0)
    private void ownTag(LivingEntity entity, double distance, CallbackInfoReturnable<Boolean> cir) {
        if (Config.on("Nametags") && entity == MinecraftClient.getInstance().player) cir.setReturnValue(true);
    }
}
