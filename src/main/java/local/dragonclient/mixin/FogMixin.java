package local.dragonclient.mixin;

import local.dragonclient.Config;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public class FogMixin {
    // "Fog" removes ordinary distance fog. Lava and powder snow are left alone.
    // "No water effects" also removes underwater fog.
    @Inject(method = "applyFog", at = @At("HEAD"), cancellable = true)
    private static void noFog(Camera camera, BackgroundRenderer.FogType type, Vector4f color,
            float viewDistance, boolean thickenFog, float tickDelta, CallbackInfoReturnable<Fog> cir) {
        CameraSubmersionType in = camera.getSubmersionType();
        boolean air = in == CameraSubmersionType.NONE && Config.on("Fog");
        boolean water = in == CameraSubmersionType.WATER && Config.on("No water effects");
        if (air || water) cir.setReturnValue(Fog.DUMMY);
    }
}
