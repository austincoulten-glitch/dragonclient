package local.dragonclient;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** A floppy little dragon that can be grabbed and thrown. It gets back up after a moment. */
public final class DragonRagdoll {
    private static final Identifier HEAD = Identifier.of("dragonclient", "dragon_head.png");
    // head, chest, hip, left hand, right hand, left foot, right foot, tail 1, tail 2
    private static final float[][] POSE = {
            {0, -30}, {0, -8}, {0, 14}, {-19, 6}, {19, 6}, {-10, 36}, {10, 36}, {18, 24}, {32, 30}};
    private static final int[][] LINKS = {
            {0, 1}, {1, 2}, {1, 3}, {1, 4}, {2, 5}, {2, 6}, {2, 7}, {7, 8}, {0, 2}};

    private final float[][] p = new float[POSE.length][2];
    private final float[][] old = new float[POSE.length][2];
    private boolean placed;
    private int held = -1;
    private long restSince;
    private long last;

    private float minX, maxX, floor;

    private void place(float cx, float cy) {
        for (int i = 0; i < p.length; i++) {
            p[i][0] = old[i][0] = cx + POSE[i][0];
            p[i][1] = old[i][1] = cy + POSE[i][1];
        }
        placed = true;
        restSince = Theme.now();
    }

    public void render(DrawContext context, float left, float right, float bottom, int mouseX, int mouseY) {
        minX = left;
        maxX = right;
        floor = bottom;
        if (!placed || p[2][0] < left - 60 || p[2][0] > right + 60) place((left + right) / 2, bottom - 38);
        long now = Theme.now();
        int steps = (int) Math.min(4, (now - last) / 16);
        if (steps > 0) last = now;
        for (int s = 0; s < steps; s++) step(mouseX, mouseY);
        draw(context);
    }

    private void step(int mouseX, int mouseY) {
        boolean standing = held < 0 && Theme.now() - restSince > 2500;
        for (int i = 0; i < p.length; i++) {
            float vx = (p[i][0] - old[i][0]) * 0.98f;
            float vy = (p[i][1] - old[i][1]) * 0.98f;
            old[i][0] = p[i][0];
            old[i][1] = p[i][1];
            p[i][0] += vx;
            p[i][1] += vy + 0.35f;
        }
        if (held >= 0) {
            p[held][0] = mouseX;
            p[held][1] = mouseY;
        }
        if (standing) {
            float cx = Math.max(minX + 34, Math.min(maxX - 34, p[2][0]));
            float breathe = Theme.wave(450.0, 0) * 1.5f;
            for (int i = 0; i < p.length; i++) {
                float ty = floor - 36 + POSE[i][1] - 2 + (i < 2 ? breathe : 0);
                float tx = cx + POSE[i][0] + (i == 4 ? Theme.wave(220.0, 0) * 5 : 0);
                p[i][0] += (tx - p[i][0]) * 0.12f;
                p[i][1] += (ty - p[i][1]) * 0.12f;
            }
        }
        for (int round = 0; round < 6; round++) {
            for (int[] link : LINKS) {
                float[] a = p[link[0]];
                float[] b = p[link[1]];
                float rx = POSE[link[1]][0] - POSE[link[0]][0];
                float ry = POSE[link[1]][1] - POSE[link[0]][1];
                float rest = (float) Math.sqrt(rx * rx + ry * ry);
                float dx = b[0] - a[0];
                float dy = b[1] - a[1];
                float length = Math.max(0.001f, (float) Math.sqrt(dx * dx + dy * dy));
                float push = (length - rest) / length * 0.5f;
                a[0] += dx * push;
                a[1] += dy * push;
                b[0] -= dx * push;
                b[1] -= dy * push;
            }
            for (int i = 0; i < p.length; i++) {
                float r = i == 0 ? 14 : 3;
                if (p[i][0] < minX + r) p[i][0] = minX + r;
                if (p[i][0] > maxX - r) p[i][0] = maxX - r;
                if (p[i][1] < r) p[i][1] = r;
                if (p[i][1] > floor - r) {
                    p[i][1] = floor - r;
                    old[i][0] += (p[i][0] - old[i][0]) * 0.3f;
                }
            }
        }
    }

    private void limb(DrawContext context, int from, int to, int thick, int color) {
        float dx = p[to][0] - p[from][0];
        float dy = p[to][1] - p[from][1];
        int length = Math.round((float) Math.sqrt(dx * dx + dy * dy));
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(p[from][0], p[from][1]);
        context.getMatrices().rotate((float) Math.atan2(dy, dx));
        context.fill(-2, -thick / 2 - 1, length + 3, thick / 2 + 1, 0xFF140A20);
        context.fill(-1, -thick / 2, length + 2, thick / 2, color);
        context.getMatrices().popMatrix();
    }

    private void wing(DrawContext context, int side) {
        float flap = Theme.wave(260.0, 0) * 0.25f;
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(p[1][0], p[1][1]);
        context.getMatrices().scale(side, 1);
        context.getMatrices().rotate(-0.45f + flap);
        for (int i = 0; i < 6; i++) {
            context.fill(4 + i * 4, -3 - i, 8 + i * 4, 9 - i * 2, i % 2 == 0 ? 0xFF6E32B4 : 0xFF582892);
            context.fill(4 + i * 4, -4 - i, 8 + i * 4, -3 - i, 0xFFE8B84C);
        }
        context.getMatrices().popMatrix();
    }

    private void draw(DrawContext context) {
        wing(context, -1);
        wing(context, 1);
        limb(context, 2, 7, 8, 0xFF7A38C0);
        limb(context, 7, 8, 5, 0xFF7A38C0);
        limb(context, 2, 5, 8, 0xFF7033B4);
        limb(context, 2, 6, 8, 0xFF7033B4);
        limb(context, 1, 2, 18, 0xFF803EC8);
        limb(context, 1, 2, 8, 0xFFAA68EE);
        limb(context, 1, 3, 7, 0xFF8E48D8);
        limb(context, 1, 4, 7, 0xFF8E48D8);
        float angle = (float) Math.atan2(p[0][0] - p[1][0], p[1][1] - p[0][1]);
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(p[0][0], p[0][1]);
        context.getMatrices().rotate(angle);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, HEAD, -22, -22, 0f, 0f, 44, 44, 44, 44);
        context.getMatrices().popMatrix();
    }

    public boolean grab(double mx, double my) {
        float best = 22 * 22;
        for (int i = 0; i < p.length; i++) {
            float dx = (float) mx - p[i][0];
            float dy = (float) my - p[i][1];
            if (dx * dx + dy * dy < best) {
                best = dx * dx + dy * dy;
                held = i;
            }
        }
        return held >= 0;
    }

    public void release() {
        if (held >= 0) restSince = Theme.now();
        held = -1;
    }
}
