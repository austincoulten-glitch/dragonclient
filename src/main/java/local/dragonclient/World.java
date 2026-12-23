package local.dragonclient;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

/** Jump circles, the target ring and the block outline. */
public final class World {
    private record Circle(Vec3d at, long born) {}

    private static final List<Circle> CIRCLES = new ArrayList<>();
    private static final Identifier WHITE = Identifier.of("dragonclient", "white.png");
    private static final String[] STYLES = {"logo", "ring", "rune"};
    private static boolean wasOnGround = true;
    /** A normal that points "up" on screen, so the game lights everything evenly from any camera angle. */
    private static org.joml.Vector3f lit = new org.joml.Vector3f(0f, 1f, 0f);

    /** Which world render event draws things: 0 before entities, 1 after entities, 2 before translucent. */
    public static int event = 1;

    public static void register() {
        WorldRenderEvents.BEFORE_ENTITIES.register(context -> {
            if (event == 0) render(context);
        });
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (event == 1) render(context);
        });
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(context -> {
            if (event == 2) render(context);
        });
    }

    public static void tick(MinecraftClient client) {
        boolean ground = client.player.isOnGround();
        if (Config.on("Jump circles") && wasOnGround && !ground && client.player.getVelocity().y > 0) {
            spawn(client);
        }
        wasOnGround = ground;
    }

    public static int spawned;

    public static void spawn(MinecraftClient client) {
        spawned++;
        CIRCLES.add(new Circle(new Vec3d(client.player.lastX, client.player.lastY, client.player.lastZ), Theme.now()));
    }

    private static Identifier circleTexture() {
        int i = Math.max(0, Math.min(2, (int) Config.num("circle.style", 0)));
        return Identifier.of("dragonclient", "circle_" + STYLES[i] + ".png");
    }

    private static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;
        Vec3d camera = context.worldState().cameraRenderState.pos;
        lit = new org.joml.Vector3f(0f, 1f, 0f).rotate(context.worldState().cameraRenderState.orientation);
        MatrixStack matrices = context.matrices();
        int accent = Config.color("accent", Theme.LIGHT);

        float life = Config.num("circle.seconds", 1.2f) * 1000f;
        CIRCLES.removeIf(c -> Theme.now() - c.born() > life);
        if (!CIRCLES.isEmpty()) {
            List<Circle> list = new ArrayList<>(CIRCLES);
            float size = Config.num("circle.size", 1.2f);
            int tint = (int) Config.num("circle.style", 0) == 0 ? 0xFFFFFFFF : accent; // the logo keeps its own colors
            context.commandQueue().submitCustom(matrices, RenderLayers.entityTranslucentEmissive(circleTexture()),
                    (entry, buffer) -> {
                        for (Circle c : list) {
                            float t = (Theme.now() - c.born()) / life;
                            float grow = 1f - (1f - t) * (1f - t) * (1f - t);
                            disc(entry, buffer, camera, c.at(), size * (0.2f + 0.8f * grow), t * 2.5f,
                                    Theme.alpha(tint, Math.min(1f, (1f - t) * 1.8f)));
                        }
                    });
        }

        if (Config.on("Target") && client.targetedEntity instanceof LivingEntity living && living.isAlive()) {
            double h = living.getHeight() * (0.5 + 0.45 * Math.sin(Theme.now() / 350.0));
            Vec3d at = new Vec3d(living.getX(), living.getY() + h, living.getZ());
            float radius = living.getWidth();
            context.commandQueue().submitCustom(matrices,
                    RenderLayers.entityTranslucentEmissive(Identifier.of("dragonclient", "circle_rune.png")),
                    (entry, buffer) -> disc(entry, buffer, camera, at, radius, Theme.now() / 700f, accent));
        }

        if ((Config.on("Block outline") || Config.on("Smooth outline")) && client.crosshairTarget instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK) {
            VoxelShape shape = client.world.getBlockState(hit.getBlockPos()).getOutlineShape(client.world, hit.getBlockPos());
            if (!shape.isEmpty()) {
                double x = hit.getBlockPos().getX() - camera.x;
                double y = hit.getBlockPos().getY() - camera.y;
                double z = hit.getBlockPos().getZ() - camera.z;
                float r = Config.num("outline.width", 2f) * 0.005f;
                boolean edges = Config.on("Block outline");
                boolean fill = Config.on("Smooth outline");
                context.commandQueue().submitCustom(matrices, RenderLayers.entityTranslucentEmissive(WHITE),
                        (entry, buffer) -> {
                            if (fill) {
                                float pulse = 0.14f + 0.06f * (float) Math.sin(Theme.now() / 300.0);
                                var box = shape.getBoundingBox();
                                bar(entry, buffer, Theme.alpha(accent, pulse), (float) (x + box.minX) - 0.002f,
                                        (float) (y + box.minY) - 0.002f, (float) (z + box.minZ) - 0.002f,
                                        (float) (x + box.maxX) + 0.002f, (float) (y + box.maxY) + 0.002f,
                                        (float) (z + box.maxZ) + 0.002f);
                            }
                            if (edges) {
                                shape.forEachEdge((x0, y0, z0, x1, y1, z1) -> bar(entry, buffer, accent,
                                        (float) (x + Math.min(x0, x1)) - r, (float) (y + Math.min(y0, y1)) - r,
                                        (float) (z + Math.min(z0, z1)) - r, (float) (x + Math.max(x0, x1)) + r,
                                        (float) (y + Math.max(y0, y1)) + r, (float) (z + Math.max(z0, z1)) + r));
                            }
                        });
            }
        }
    }

    /** A flat textured square lying on the ground, turned by the given angle. */
    private static void disc(MatrixStack.Entry e, VertexConsumer v, Vec3d camera, Vec3d at, float radius,
            float angle, int color) {
        float x = (float) (at.x - camera.x), y = (float) (at.y - camera.y) + 0.02f, z = (float) (at.z - camera.z);
        float[][] uv = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
        float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
        for (boolean back : new boolean[] {false, true}) {
            for (int i = 0; i < 4; i++) {
                float[] t = uv[back ? 3 - i : i];
                float dx = (t[0] * 2 - 1) * radius, dz = (t[1] * 2 - 1) * radius;
                point(e, v, x + dx * cos - dz * sin, y, z + dx * sin + dz * cos, t[0], t[1], color);
            }
        }
    }

    private static void bar(MatrixStack.Entry e, VertexConsumer v, int color,
            float x0, float y0, float z0, float x1, float y1, float z1) {
        float[][] faces = {
                {x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1}, {x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0},
                {x0, y1, z0, x1, y1, z0, x1, y0, z0, x0, y0, z0}, {x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1},
                {x0, y1, z1, x0, y1, z0, x0, y0, z0, x0, y0, z1}, {x1, y1, z0, x1, y1, z1, x1, y0, z1, x1, y0, z0}};
        for (float[] f : faces) {
            for (int i = 0; i < 4; i++) point(e, v, f[i * 3], f[i * 3 + 1], f[i * 3 + 2], 0.5f, 0.5f, color);
        }
    }

    private static void point(MatrixStack.Entry e, VertexConsumer v, float x, float y, float z, float u, float t,
            int color) {
        v.vertex(e, x, y, z).color(color).texture(u, t).overlay(OverlayTexture.DEFAULT_UV)
                .light(0xF000F0).normal(e, lit.x, lit.y, lit.z);
    }
}
