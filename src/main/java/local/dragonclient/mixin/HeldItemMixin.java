package local.dragonclient.mixin;

import local.dragonclient.Config;
import local.dragonclient.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemMixin {
    // "No hand dip": items stay up instead of dropping while re-equipping.
    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private float noDip(float equip) {
        return Config.on("No hand dip") ? 0f : equip;
    }

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void before(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
            float swing, ItemStack item, float equip, MatrixStack matrices,
            OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.push();
        MinecraftClient client = MinecraftClient.getInstance();
        if (Config.on("Block animation") && hand == Hand.MAIN_HAND && item.isIn(ItemTags.SWORDS)
                && client.options.useKey.isPressed()) {
            matrices.translate(-0.18f, 0.05f, 0f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(35f));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(25f));
        }
        if (Config.on("Viewmodel effects")) { // gentle float and sway
            matrices.translate(0f, Theme.wave(400.0, 0) * 0.025f, 0f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(Theme.wave(600.0, 1) * 3f));
        }
        if (Config.on("Viewmodel")) {
            float side = hand == Hand.MAIN_HAND ? 1f : -1f;
            matrices.translate(side * Config.num("viewmodel.x", 0f),
                    Config.num("viewmodel.y", 0f), Config.num("viewmodel.z", 0f));
            float s = Config.num("viewmodel.scale", 1f);
            matrices.scale(s, s, s);
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void after(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
            float swing, ItemStack item, float equip, MatrixStack matrices,
            OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
