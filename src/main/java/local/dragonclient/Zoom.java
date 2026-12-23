package local.dragonclient;

/** Smooth zoom: eases in when the key is held and back out when released. */
public final class Zoom {
    private static float current = 1f;

    public static float update() {
        float target = DragonClient.zoomKey.isPressed() ? Math.max(1f, Config.num("zoom.factor", 4f)) : 1f;
        current += (target - current) * 0.22f;
        if (Math.abs(target - current) < 0.002f) current = target;
        return current;
    }
}
