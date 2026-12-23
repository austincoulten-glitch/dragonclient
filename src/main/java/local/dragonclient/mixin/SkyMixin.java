package local.dragonclient.mixin;

import local.dragonclient.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** "Sky" and "Custom sky": tint the sky and horizon color in worlds that have a sky. */
@Mixin(FogRenderer.class)
public class SkyMixin {
    @Inject(method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
            at = @At("RETURN"), require = 0)
    private void tint(Camera camera, int viewDistance, RenderTickCounter counter, float skyDarkness,
            ClientWorld world, CallbackInfoReturnable<Vector4f> cir) {
        boolean custom = Config.on("Custom sky");
        if ((!custom && !Config.on("Sky")) || !world.getDimension().hasSkyLight()) return;
        if (MinecraftClient.getInstance().gameRenderer.getCamera().getSubmersionType()
                != net.minecraft.block.enums.CameraSubmersionType.NONE) return;
        int color = custom ? Config.color("sky.color", 0xFF2A1048) : 0xFF3A1A66;
        float amount = custom ? 1f : 0.6f;
        Vector4f c = cir.getReturnValue();
        c.x += (((color >> 16) & 255) / 255f - c.x) * amount;
        c.y += (((color >> 8) & 255) / 255f - c.y) * amount;
        c.z += ((color & 255) / 255f - c.z) * amount;
    }
}
