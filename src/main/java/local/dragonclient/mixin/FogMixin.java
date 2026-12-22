package local.dragonclient.mixin;

import local.dragonclient.Config;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Pushes the fog distances far away. "Fog" covers open air and "No water effects"
 * covers water. Lava and powder snow are left alone.
 */
@Mixin(FogRenderer.class)
public class FogMixin {
    @ModifyVariable(method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float environmentStart(float value) {
        return far(value);
    }

    @ModifyVariable(method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float environmentEnd(float value) {
        return far(value);
    }

    @ModifyVariable(method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private float renderStart(float value) {
        return far(value);
    }

    @ModifyVariable(method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private float renderEnd(float value) {
        return far(value);
    }

    private static float far(float value) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.gameRenderer == null) return value; // still starting up
        CameraSubmersionType in = client.gameRenderer.getCamera().getSubmersionType();
        boolean air = in == CameraSubmersionType.NONE && Config.on("Fog");
        boolean water = in == CameraSubmersionType.WATER && Config.on("No water effects");
        return air || water ? 1_000_000f : value;
    }
}
