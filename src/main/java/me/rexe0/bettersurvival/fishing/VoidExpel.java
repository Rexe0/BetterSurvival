package me.rexe0.bettersurvival.fishing;

import me.rexe0.bettersurvival.util.RandomUtil;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class VoidExpel {
    private static final double YAW_RANGE = 90;
    private static final double PITCH_RANGE = 22.5;

    private static final double MIN_DISTANCE = 4;
    private static final double MAX_DISTANCE = 7;
    private static final double FALLBACK_MIN_DISTANCE = 1.5;
    private static final double INDICATOR_RADIUS = 0.3;

    private static final double MIN_START_ANGLE = Math.toRadians(15);
    private static final double AIM_TOLERANCE = Math.toRadians(5);
    private static final double TRAIL_SPACING_DEGREES = 2;
    private static final int ATTEMPTS = 40;

    private static final Particle.DustOptions INDICATOR_DUST =
            new Particle.DustOptions(Color.fromRGB(170, 0, 255), 1.5f);

    private final Player player;

    private Location indicator;
    private double startAngle;
    private int ticks;

    public VoidExpel(Player player) {
        this.player = player;
        generateIndicator();
    }

    // Returns true if the player aimed at the indicator during this tick
    public boolean tick() {
        ticks++;
        if (indicator == null || !indicator.getWorld().equals(player.getWorld())) {
            generateIndicator();
            return false;
        }

        double angle = angleToIndicator(indicator);
        if (angle <= AIM_TOLERANCE) {

            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.6f, 2);
            player.playSound(player.getLocation(), Sound.BLOCK_TRIAL_SPAWNER_SPAWN_MOB, 0.4f, 1.5f);

            generateIndicator();
            return true;
        }

        if (ticks % 2 == 0) {
            drawIndicator();
            drawTrail(angle);
        }
        return false;
    }

    private double angleToIndicator(Location target) {
        Location eye = player.getEyeLocation();
        Vector toTarget = target.toVector().subtract(eye.toVector());
        return eye.getDirection().angle(toTarget);
    }

    private void generateIndicator() {
        indicator = null;
        Location eye = player.getEyeLocation();

        Location fallback = null;
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            float yaw = (float) (eye.getYaw() + RandomUtil.getRandom().nextDouble(-YAW_RANGE, YAW_RANGE));
            double pitchOffset = RandomUtil.getRandom().nextDouble(-PITCH_RANGE, PITCH_RANGE);
            float pitch = (float) Math.max(-90, Math.min(90, eye.getPitch() + pitchOffset));

            Location aim = eye.clone();
            aim.setYaw(yaw);
            aim.setPitch(pitch);
            Vector direction = aim.getDirection();

            double distance = RandomUtil.getRandom().nextDouble(MIN_DISTANCE, MAX_DISTANCE);
            var hit = eye.getWorld().rayTraceBlocks(eye, direction, distance + INDICATOR_RADIUS,
                    FluidCollisionMode.NEVER, true);
            if (hit != null)
                distance = hit.getHitPosition().distance(eye.toVector()) - INDICATOR_RADIUS * 2;
            if (distance < FALLBACK_MIN_DISTANCE) continue;

            Location candidate = eye.clone().add(direction.multiply(distance));
            if (!isClear(candidate)) continue;

            double angle = angleToIndicator(candidate);
            if (angle < MIN_START_ANGLE) continue;

            if (hit == null) {
                setIndicator(candidate, angle);
                return;
            }
            fallback = candidate;
        }

        if (fallback != null)
            setIndicator(fallback, angleToIndicator(fallback));
    }

    private void setIndicator(Location location, double angle) {
        indicator = location;
        startAngle = angle;
    }

    private boolean isClear(Location center) {
        World world = center.getWorld();
        for (int x = -1; x <= 1; x += 2)
            for (int y = -1; y <= 1; y += 2)
                for (int z = -1; z <= 1; z += 2) {
                    Location corner = center.clone().add(
                            x * INDICATOR_RADIUS, y * INDICATOR_RADIUS, z * INDICATOR_RADIUS);
                    if (!world.getBlockAt(corner).isPassable()) return false;
                }
        return true;
    }

    private void drawIndicator() {
        player.spawnParticle(Particle.DUST, indicator, 8, 0.1, 0.1, 0.1, 0, INDICATOR_DUST);
    }

    private void drawTrail(double angle) {
        Location eye = player.getEyeLocation();
        Vector toTarget = indicator.toVector().subtract(eye.toVector());
        double distance = toTarget.length();
        Location target = eye.clone().setDirection(toTarget);

        // Wrapped to [-180, 180] so the trail takes the shorter way around
        double yawDelta = Math.IEEEremainder(target.getYaw() - eye.getYaw(), 360);
        double pitchDelta = target.getPitch() - eye.getPitch();

        double closeness = Math.max(0, Math.min(1, 1 - (angle - AIM_TOLERANCE) / (startAngle - AIM_TOLERANCE)));
        Color color = Color.fromRGB(
                (int) Math.round(255 * (1 - closeness)),
                (int) Math.round(255 * closeness),
                0);
        Particle.DustOptions dust = new Particle.DustOptions(color, 0.6f);

        int points = (int) Math.ceil(Math.toDegrees(angle) / TRAIL_SPACING_DEGREES);
        for (int i = 1; i < points; i++) {
            double t = (double) i / points;
            Location step = eye.clone();
            step.setYaw((float) (eye.getYaw() + yawDelta * t));
            step.setPitch((float) (eye.getPitch() + pitchDelta * t));
            Location point = eye.clone().add(step.getDirection().multiply(distance));
            player.spawnParticle(Particle.DUST, point, 1, 0, 0, 0, 0, dust);
        }
    }
}