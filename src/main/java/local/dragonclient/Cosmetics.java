package local.dragonclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Identifier;

/** Hats drawn on your own player: a 3D dragon head and a cone hat. */
public class Cosmetics extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier WHITE = Identifier.of("dragonclient", "white.png");

    public Cosmetics(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
            PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || state.id != client.player.getId() || state.invisible) return;
        boolean dragon = Config.on("Dragon hat");
        boolean cone = Config.on("China hat");
        if (Config.on("Sword on your hip") && client.player.getInventory().containsAny(
                stack -> stack.isIn(ItemTags.SWORDS))) {
            matrices.push();
            getContextModel().body.applyTransform(matrices);
            queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(WHITE),
                    (entry, buffer) -> sword(entry, buffer, light));
            matrices.pop();
        }
        if (Config.on("Realistic capes")) {
            matrices.push();
            getContextModel().body.applyTransform(matrices);
            boolean moving = client.player.getVelocity().horizontalLengthSquared() > 0.001;
            queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(WHITE),
                    (entry, buffer) -> cape(entry, buffer, light, moving));
            queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(Identifier.of("dragonclient", "dragon_head.png")),
                    (entry, buffer) -> emblem(entry, buffer, light, moving));
            matrices.pop();
        }
        if (!dragon && !cone) return;

        matrices.push();
        getContextModel().getHead().applyTransform(matrices);
        float size = Config.num("hat.size", 1f);
        matrices.scale(size, size, size);
        if (dragon) {
            queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(WHITE),
                    (entry, buffer) -> dragonHead(entry, buffer, light));
        } else {
            queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(WHITE),
                    (entry, buffer) -> cone(entry, buffer, light));
        }
        matrices.pop();
    }

    // Units are skin pixels. Up is negative y and the face looks toward negative z.
    private static void dragonHead(MatrixStack.Entry e, VertexConsumer v, int light) {
        int purple = 0xFF803EC8, pale = 0xFFAA68EE, dark = 0xFF582892, gold = 0xFFE8B84C;
        int bone = 0xFFF4EEDC, eye = 0xFF78FFBE, ink = 0xFF140A20;
        box(e, v, light, -3, -14, -2.5f, 3, -8.5f, 3, purple);      // skull
        box(e, v, light, -2, -11.5f, -5.5f, 2, -8.5f, -2.5f, pale); // snout
        box(e, v, light, -1.4f, -11, -5.6f, -0.6f, -10.2f, -5.5f, ink);
        box(e, v, light, 0.6f, -11, -5.6f, 1.4f, -10.2f, -5.5f, ink);
        for (int side = -1; side <= 1; side += 2) {
            box(e, v, light, side * 2.4f, -13, -2.7f, side * 0.8f, -11.8f, -2.5f, eye);
            box(e, v, light, side * 1.8f, -13, -2.8f, side * 1.4f, -11.8f, -2.7f, ink);
            box(e, v, light, side * 2.8f, -16.5f, 0, side * 1.6f, -14, 1.2f, gold); // horn
            box(e, v, light, side * 4.4f, -16.5f, 0, side * 2.8f, -15.3f, 1.2f, gold);
            box(e, v, light, side * 4.4f, -15.3f, 0, side * 3.4f, -13.8f, 1.2f, gold);
            box(e, v, light, side * 4.3f, -12.5f, 0, side * 3f, -9.5f, 1, dark);    // ear
            box(e, v, light, side * 6f, -10.6f, -5.6f, side * 4.6f, -7.8f, -4.2f, bone); // bone end
        }
        box(e, v, light, -4.6f, -9.7f, -5.4f, 4.6f, -8.7f, -4.4f, bone);     // bone
        box(e, v, light, -0.5f, -15.5f, -0.5f, 0.5f, -14, 1.5f, pale);       // crest
        box(e, v, light, -3.3f, -8.8f, -2.8f, 3.3f, -8, 3.3f, 0xFF221430);   // collar
        box(e, v, light, -0.7f, -8.9f, -3.1f, 0.7f, -7.6f, -2.8f, gold);     // tag
    }

    private static void box(MatrixStack.Entry e, VertexConsumer v, int light,
            float ax, float ay, float az, float bx, float by, float bz, int color) {
        float x0 = Math.min(ax, bx) / 16, x1 = Math.max(ax, bx) / 16;
        float y0 = ay / 16, y1 = by / 16, z0 = az / 16, z1 = bz / 16;
        quad(e, v, light, color, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        quad(e, v, light, color, 0, 1, 0, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
        quad(e, v, light, color, 0, 0, -1, x0, y1, z0, x1, y1, z0, x1, y0, z0, x0, y0, z0);
        quad(e, v, light, color, 0, 0, 1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        quad(e, v, light, color, -1, 0, 0, x0, y1, z1, x0, y1, z0, x0, y0, z0, x0, y0, z1);
        quad(e, v, light, color, 1, 0, 0, x1, y1, z0, x1, y1, z1, x1, y0, z1, x1, y0, z0);
    }

    /** How far back the cape hangs at a given strip, 0 at the shoulders. */
    private static float capeZ(int strip, boolean moving) {
        float sway = (float) Math.sin(Theme.now() / (moving ? 120.0 : 500.0) - strip * 0.6) * (moving ? 0.6f : 0.15f);
        return (2.6f + strip * (moving ? 0.75f : 0.18f) + sway * strip / 10f) / 16f;
    }

    private static void cape(MatrixStack.Entry e, VertexConsumer v, int light, boolean moving) {
        for (int i = 0; i < 10; i++) {
            float y0 = i * 1.6f / 16f, y1 = (i + 1) * 1.6f / 16f;
            float z0 = capeZ(i, moving), z1 = capeZ(i + 1, moving);
            float half = 5f / 16f;
            quad(e, v, light, i == 9 ? 0xFFE8B84C : 0xFF3A1860, 0, 0, 1,
                    -half, y0, z0, half, y0, z0, half, y1, z1, -half, y1, z1);
        }
    }

    private static void emblem(MatrixStack.Entry e, VertexConsumer v, int light, boolean moving) {
        float[][] corners = {{-4, 3, 0, 0}, {4, 3, 1, 0}, {4, 7, 1, 1}, {-4, 7, 0, 1}};
        for (float[] c : corners) {
            v.vertex(e, c[0] / 16f, c[1] * 1.6f / 16f, capeZ((int) c[1], moving) + 0.004f).color(0xFFFFFFFF)
                    .texture(c[2], c[3]).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(e, 0, 0, 1);
        }
    }

    private static void sword(MatrixStack.Entry e, VertexConsumer v, int light) {
        box(e, v, light, 4.3f, 6, -0.5f, 5.1f, 10, 0.5f, 0xFF5A3A1E);      // grip
        box(e, v, light, 4.2f, 10, -2, 5.2f, 11, 2, 0xFFE8B84C);           // guard
        box(e, v, light, 4.4f, 11, -1, 5, 22, 1, 0xFFC478FF);              // blade
    }

    private static void cone(MatrixStack.Entry e, VertexConsumer v, int light) {
        float peak = -13f / 16, rim = -8.2f / 16, radius = 8f / 16;
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12, b = (i + 1) * Math.PI / 12;
            float ax = (float) Math.cos(a) * radius, az = (float) Math.sin(a) * radius;
            float bx = (float) Math.cos(b) * radius, bz = (float) Math.sin(b) * radius;
            int color = i % 2 == 0 ? 0xFF9650E6 : 0xFF7A38C0;
            quad(e, v, light, color, 0, -1, 0, 0, peak, 0, 0, peak, 0, ax, rim, az, bx, rim, bz);
        }
    }

    private static void quad(MatrixStack.Entry e, VertexConsumer v, int light, int color,
            float nx, float ny, float nz, float... c) {
        for (int i = 0; i < 4; i++) {
            v.vertex(e, c[i * 3], c[i * 3 + 1], c[i * 3 + 2]).color(color).texture(0.5f, 0.5f)
                    .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(e, nx, ny, nz);
        }
    }
}
