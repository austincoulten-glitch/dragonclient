package local.dragonclient.mixin;

import local.dragonclient.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Glow outline on your own player only, in the accent color. */
@Mixin(Entity.class)
public class GlowMixin {
    @Inject(method = "isGlowing", at = @At("HEAD"), cancellable = true)
    private void glow(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == MinecraftClient.getInstance().player && Config.on("Item and body glow")) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void color(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this == MinecraftClient.getInstance().player && Config.on("Item and body glow")) {
            cir.setReturnValue(Config.color("accent", 0xFFC478FF) & 0xFFFFFF);
        }
    }
}
