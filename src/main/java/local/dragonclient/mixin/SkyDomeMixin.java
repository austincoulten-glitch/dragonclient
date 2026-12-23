package local.dragonclient.mixin;

import local.dragonclient.Config;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Colors the dome overhead. */
@Mixin(targets = "net.minecraft.client.render.SkyRendering")
public class SkyDomeMixin {
    @ModifyVariable(method = "renderTopSky", at = @At("HEAD"), argsOnly = true, require = 0)
    private int tint(int original) {
        boolean custom = Config.on("Custom sky");
        if (!custom && !Config.on("Sky")) return original;
        var world = MinecraftClient.getInstance().world;
        if (world == null || !world.getDimension().hasSkyLight()) return original;
        int target = custom ? Config.color("sky.color", 0xFF2A1048) : 0xFF3A1A66;
        float amount = custom ? 1f : 0.6f;
        int out = original & 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = (original >> shift) & 255, b = (target >> shift) & 255;
            out |= ((int) (a + (b - a) * amount) & 255) << shift;
        }
        return out;
    }
}
