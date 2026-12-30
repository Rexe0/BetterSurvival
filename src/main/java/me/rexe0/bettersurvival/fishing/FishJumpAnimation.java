package me.rexe0.bettersurvival.fishing;

import org.bukkit.*;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

final class FishJumpAnimation extends BukkitRunnable {
    private static final Material[] FISH = {
            Material.COD, Material.SALMON, Material.TROPICAL_FISH
    };
    private static final int STEP_TICKS = 2;
    private static final int JUMP_TICKS = 20;

    private final ItemDisplay display;
    private final Location start;
    private final double travelX;
    private final double travelZ;
    private final double height;
    private final Set<ItemDisplay> displays;
    private final Particle splash;
    private int age;

    private FishJumpAnimation(ItemDisplay display, Location start, Set<ItemDisplay> displays, Particle splash) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double direction = random.nextDouble(Math.PI * 2);
        this.display = display;
        this.start = start;
        this.travelX = Math.cos(direction) * 0.8;
        this.travelZ = Math.sin(direction) * 0.8;
        this.height = random.nextDouble(0.7, 1.4);
        this.displays = displays;
        this.splash = splash;

    }
    static void start(Plugin plugin, Location center, boolean inVoid, Set<ItemDisplay> displays) {

        ThreadLocalRandom random = ThreadLocalRandom.current();
        double angle = random.nextDouble(Math.PI * 2);
        double distance = Math.sqrt(random.nextDouble()) * (ChummedWaterManager.ChummedWater.RADIUS - 0.8);
        Location start = center.add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance);
        World world = start.getWorld();

        if (!world.isChunkLoaded(start.getBlockX() >> 4, start.getBlockZ() >> 4)
                || !ChummedWaterManager.isOpen(start.getBlock(), inVoid)) return;


        ItemDisplay display = world.spawn(start, ItemDisplay.class, entity -> {
            entity.setItemStack(new ItemStack(FISH[random.nextInt(FISH.length)]));
            entity.setBillboard(Display.Billboard.VERTICAL);
            entity.setPersistent(false);
            entity.setTeleportDuration(STEP_TICKS);
            entity.setTransformation(transformation(0.8f));
        });
        displays.add(display);

        Particle splash = start.getWorld().getEnvironment() == World.Environment.NETHER ? Particle.LAVA : (inVoid ? Particle.REVERSE_PORTAL : Particle.SPLASH);
        world.spawnParticle(splash, start, splash == Particle.LAVA ? 2 : 12, 0.15, 0.05, 0.15, 0);
        new FishJumpAnimation(display, start, displays, splash).runTaskTimer(plugin, STEP_TICKS, STEP_TICKS);
    }

    @Override
    public void run() {
        age += STEP_TICKS;
        if (!display.isValid() || age > JUMP_TICKS) {
            if (display.isValid()) {
                start.getWorld().spawnParticle(splash, display.getLocation(), splash == Particle.LAVA ? 2 : 12, 0.15, 0.05, 0.15, 0);
                if (splash == Particle.REVERSE_PORTAL) {
                    start.getWorld().playSound(display.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.4f, 2f);
                    start.getWorld().playSound(display.getLocation(), Sound.ENTITY_BREEZE_WIND_BURST, 0.2f, 1f);
                } else
                    start.getWorld().playSound(display.getLocation(), Sound.ENTITY_DOLPHIN_SPLASH, 0.6f, 1.2f);
            }
            display.remove();
            displays.remove(display);
            cancel();
            return;
        }

        float progress = (float) age / JUMP_TICKS;
        double lift = 4 * height * progress * (1 - progress);
        display.teleport(start.clone().add(travelX * progress, lift, travelZ * progress));

        display.setInterpolationDelay(0);
        display.setInterpolationDuration(STEP_TICKS);
        display.setTransformation(transformation(0.8f - 1.6f * progress));
    }

    private static Transformation transformation(float tilt) {
        return new Transformation(
                new Vector3f(),
                new Quaternionf().rotateZ(tilt),
                new Vector3f(0.6f),
                new Quaternionf());
    }
}