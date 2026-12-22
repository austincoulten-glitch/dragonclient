package local.dragonclient;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.random.Random;

/** Particle modules. Everything here is drawn only on your own screen. */
public final class Effects {
    private static final Random RANDOM = Random.create();
    private static LivingEntity target;
    private static long targetSince;
    private static boolean wasOnGround = true;
    private static int age;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (world.isClient() && player == client.player) {
                if (Config.on("Hit effects")) {
                    burst(ParticleTypes.ENCHANTED_HIT, entity.getX(), entity.getBodyY(0.6), entity.getZ(), 14, 0.4);
                }
                if (entity instanceof LivingEntity living) {
                    target = living;
                    targetSince = Theme.now();
                }
            }
            return ActionResult.PASS;
        });
    }

    private static void spawn(ParticleEffect type, double x, double y, double z, double vx, double vy, double vz) {
        MinecraftClient.getInstance().world.addParticleClient(type, x, y, z, vx, vy, vz);
    }

    private static void burst(ParticleEffect type, double x, double y, double z, int count, double speed) {
        for (int i = 0; i < count; i++) {
            spawn(type, x, y, z, (RANDOM.nextDouble() - 0.5) * speed, (RANDOM.nextDouble() - 0.3) * speed,
                    (RANDOM.nextDouble() - 0.5) * speed);
        }
    }

    private static Set<Entity> explosives = new HashSet<>();
    private static final Set<Entity> fallen = Collections.newSetFromMap(new WeakHashMap<>());

    /** Death animations and explosion bursts. */
    private static void watch(MinecraftClient client) {
        Set<Entity> now = new HashSet<>();
        for (Entity entity : client.world.getEntities()) {
            if (entity instanceof TntEntity || entity instanceof CreeperEntity) now.add(entity);
            if (entity instanceof LivingEntity living && living.isDead() && fallen.add(living)
                    && Config.on("Death animations")) {
                burst(ParticleTypes.SOUL_FIRE_FLAME, living.getX(), living.getBodyY(0.5), living.getZ(), 30, 0.25);
            }
        }
        for (Entity old : explosives) {
            boolean exploded = old instanceof TntEntity || (old instanceof CreeperEntity c && c.getFuseSpeed() > 0);
            if (!now.contains(old) && exploded && Config.on("Explosions")) {
                burst(ParticleTypes.END_ROD, old.getX(), old.getY() + 0.5, old.getZ(), 80, 1.2);
            }
        }
        explosives = now;
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        age++;
        double x = player.getX(), y = player.getY(), z = player.getZ();

        watch(client);
        if (Config.on("Hand sway")) { // "Hand sway" holds your hand still while you turn.
            player.renderYaw = player.lastRenderYaw = player.getYaw();
            player.renderPitch = player.lastRenderPitch = player.getPitch();
        }
        if (target != null) {
            if (Theme.now() - targetSince > 8000) {
                target = null;
            } else if (target.isDead()) {
                if (Config.on("Kill effects")) {
                    burst(ParticleTypes.TOTEM_OF_UNDYING, target.getX(), target.getBodyY(0.5), target.getZ(), 40, 0.6);
                }
                target = null;
            }
        }
        if (Config.on("Auras")) {
            double a = age * 0.3;
            for (int i = 0; i < 2; i++) {
                double angle = a + i * Math.PI;
                spawn(ParticleTypes.WITCH, x + Math.cos(angle) * 0.8, y + 0.2, z + Math.sin(angle) * 0.8, 0, 0, 0);
            }
        }
        boolean moving = Math.abs(x - player.lastX) + Math.abs(z - player.lastZ) > 0.05;
        if (Config.on("Trails") && moving) {
            spawn(ParticleTypes.REVERSE_PORTAL, x, y + 0.15, z, 0, 0.01, 0);
        }
        boolean onGround = player.isOnGround();
        if (Config.on("Jump & land") && onGround != wasOnGround) {
            for (int i = 0; i < 16; i++) {
                double angle = i * Math.PI / 8;
                spawn(ParticleTypes.CLOUD, x, y + 0.05, z, Math.cos(angle) * 0.12, 0, Math.sin(angle) * 0.12);
            }
        }
        wasOnGround = onGround;
        if (Config.on("Ambient particles") && age % 3 == 0) {
            spawn(ParticleTypes.END_ROD, x + (RANDOM.nextDouble() - 0.5) * 16, y + RANDOM.nextDouble() * 6,
                    z + (RANDOM.nextDouble() - 0.5) * 16, 0, 0.01, 0);
        }
    }
}
