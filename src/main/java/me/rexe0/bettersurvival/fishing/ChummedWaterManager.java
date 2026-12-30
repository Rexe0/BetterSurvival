package me.rexe0.bettersurvival.fishing;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public final class ChummedWaterManager {
    private static final Particle.DustOptions CHUM_DUST =
            new Particle.DustOptions(Color.fromRGB(120, 40, 30), 1.2f);

    private final Plugin plugin;
    private final List<ChummedWater> waters = new ArrayList<>();
    private final Set<ItemDisplay> displays = new HashSet<>();

    public ChummedWaterManager(Plugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getScheduler()
                .runTaskTimer(plugin, this::tick, 2, 2);
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::speedUpHooks, 1L, 1L);
    }
    private void speedUpHooks() {
        if (waters.isEmpty()) return;

        for (World world : plugin.getServer().getWorlds()) {
            for (FishHook hook : world.getEntitiesByClass(FishHook.class)) {
                if (hook.getState() != FishHook.HookState.BOBBING || hook.getWaitTime() <= 1)
                    continue;

                // Chummed waters shave off the min time for luring
                if (hook.getWaitTime() < 25*getTier(hook))
                    hook.setWaitTime(1);
            }
        }
    }
    // Places chummed water on the surface of the water at, or directly below, the location.
    public Optional<ChummedWater> place(Location location, int tier) {
        Block block = location.getBlock();
        if (!isLiquid(block)) {
            block = block.getRelative(BlockFace.DOWN);
        }
        if (!isLiquid(block)) {
            return Optional.empty();
        }
        while (block.getY() < block.getWorld().getMaxHeight() - 1
                && isLiquid(block.getRelative(BlockFace.UP))) {
            block = block.getRelative(BlockFace.UP);
        }
        return Optional.of(add(block.getLocation().add(0.5, 0.9, 0.5), tier, false));
    }
    public Optional<ChummedWater> placeVoid(Location location, int tier) {
        if (location.getWorld().getEnvironment() != World.Environment.THE_END
                || !isVoidBelow(location.getBlock())) {
            return Optional.empty();
        }
        Location center = new Location(location.getWorld(), location.getX(), location.getY(), location.getZ());
        return Optional.of(add(center, tier, true));
    }

    private ChummedWater add(Location center, int tier, boolean inVoid) {
        if (tier < 1 || tier > 5) {
            throw new IllegalArgumentException("Tier must be between 1 and 5");
        }
        ChummedWater water = new ChummedWater(center, tier, inVoid);
        waters.add(water);
        playPlacementAnimation(water);
        return water;
    }

    public boolean remove(ChummedWater water) {
        return waters.remove(water);
    }

    // Returns the highest-tier chummed water containing the location.
    public Optional<ChummedWater> getAt(Location location) {
        return waters.stream()
                .filter(water -> water.contains(location))
                .max(Comparator.comparingInt(ChummedWater::getTier));
    }

    // Returns the tier affecting a fishing rod's hook, or 0 if it is not in chummed water.
    public int getTier(FishHook hook) {
        return getAt(hook.getLocation()).map(ChummedWater::getTier).orElse(0);
    }

    public void shutdown() {
        displays.forEach(ItemDisplay::remove);
        displays.clear();
        waters.clear();
    }

    private void tick() {
        waters.removeIf(water -> water.tick(2));
        waters.forEach(this::spawnParticles);
    }

    private void spawnParticles(ChummedWater water) {
        Location center = water.getCenter();
        World world = center.getWorld();
        ThreadLocalRandom random = ThreadLocalRandom.current();

        int particleCount = 4;
        if (water.getRemainingTicks() < 20*60*3)
            particleCount = (int) Math.ceil(water.getRemainingTicks()/(20*60d));

        Particle splash = center.getWorld().getEnvironment() == World.Environment.NETHER ? Particle.LAVA : Particle.SPLASH;
        if (water.isInVoid())
            splash = Particle.PORTAL;
        for (int i = 0; i < particleCount; i++) {
            double angle = random.nextDouble(Math.PI * 2);
            double distance = Math.sqrt(random.nextDouble()) * ChummedWater.RADIUS;
            Location point = center.clone()
                    .add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance);

            if (!world.isChunkLoaded(point.getBlockX() >> 4, point.getBlockZ() >> 4)
                    || !isOpen(point.getBlock(), water.isInVoid()))
                continue;
            point.add(0, 0.1, 0);

            world.spawnParticle(Particle.DUST, point, 1, 0.1, 0.02, 0.1, 0, CHUM_DUST);
            if (i == 0)
                world.spawnParticle(splash, point, 1, 0.2, 0, 0.2, 0.01);

        }
    }

    private void playPlacementAnimation(ChummedWater water) {
        Location center = water.getCenter();
        center.getWorld().playSound(center, Sound.ITEM_BUCKET_EMPTY, 1, 0.75f);
        if (water.isInVoid())
            center.getWorld().playSound(center, Sound.ENTITY_ENDERMAN_TELEPORT, 1, 0.6f);
        else
            center.getWorld().playSound(center, Sound.BLOCK_GRAVEL_BREAK, 1.5f, 0.6f);
        new BukkitRunnable() {
            private int spawned;

            @Override
            public void run() {
                if (spawned++ >= 20 || !waters.contains(water)) {
                    cancel();
                    return;
                }
                FishJumpAnimation.start(plugin, center.clone(), water.isInVoid(), displays);
            }
        }.runTaskTimer(plugin, 0, 5);
    }

    static boolean isLiquid(Block block) {
        return switch (block.getType()) {
            case WATER, BUBBLE_COLUMN, KELP, KELP_PLANT, SEAGRASS, TALL_SEAGRASS, LAVA -> true;
            default -> block.getBlockData() instanceof Waterlogged data && data.isWaterlogged();
        };
    }
    static boolean isOpen(Block block, boolean inVoid) {
        return inVoid ? isVoidBelow(block) : isLiquid(block);
    }

    private static boolean isVoidBelow(Block block) {
        World world = block.getWorld();
        for (int y = block.getY(); y >= world.getMinHeight(); y--) {
            if (!world.getBlockAt(block.getX(), y, block.getZ()).getType().isAir()) {
                return false;
            }
        }
        return true;
    }

    public static final class ChummedWater {
        public static final double RADIUS = 4.0;

        private final Location center;
        private final int tier;
        private int remainingTicks;
        private final boolean inVoid;

        ChummedWater(Location center, int tier, boolean inVoid) {
            this.center = center;
            this.tier = tier;
            this.inVoid = inVoid;
            // lasts 5 minutes per tier
            this.remainingTicks = tier * 5 * 60* 20;
        }

        public boolean isInVoid() {
            return inVoid;
        }

        public Location getCenter() {
            return center.clone();
        }

        public int getTier() {
            return tier;
        }

        public int getRemainingTicks() {
            return remainingTicks;
        }

        public boolean contains(Location location) {
            if (!center.getWorld().equals(location.getWorld())) {
                return false;
            }
            double dx = location.getX() - center.getX();
            double dy = location.getY() - center.getY();
            double dz = location.getZ() - center.getZ();
            return dx * dx + dz * dz <= RADIUS * RADIUS && dy >= -1.5 && dy <= 1.0;
        }

        boolean tick(int elapsedTicks) {
            remainingTicks -= elapsedTicks;
            return remainingTicks <= 0;
        }
    }
}