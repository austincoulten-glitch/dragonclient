package local.dragonclient.mixin;

import local.dragonclient.Config;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.Properties.class)
public class TimeMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void fixedTime(CallbackInfoReturnable<Long> cir) {
        if (Config.on("Time changer")) cir.setReturnValue((long) Config.num("time.value", 6000f));
    }
}
