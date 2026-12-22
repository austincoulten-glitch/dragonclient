package local.dragonclient;

/** Hold Left Alt to look around without turning your character. */
public final class FreeLook {
    public static float yaw;
    public static float pitch;

    public static boolean active() {
        return Config.on("Free look") && DragonClient.freeLookKey.isPressed();
    }
}
