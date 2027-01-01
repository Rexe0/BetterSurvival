package me.rexe0.bettersurvival.gear;

import me.rexe0.bettersurvival.BetterSurvival;
import me.rexe0.bettersurvival.util.RandomUtil;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PathChanges implements Listener {
    private static final NamespacedKey SPEED_KEY = new NamespacedKey(BetterSurvival.getInstance(), "path_speed");
    private static final double SPEED_BONUS = 0.1;

    private final Set<UUID> makingPath = new HashSet<>();

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMakePath(EntityChangeBlockEvent e) {
        if (!(e.getEntity() instanceof Player player) || e.getTo() != Material.DIRT_PATH) return;
        UUID id = player.getUniqueId();
        makingPath.add(id);
        Bukkit.getScheduler().runTask(BetterSurvival.getInstance(), () -> makingPath.remove(id));
    }

    @EventHandler(ignoreCancelled = true)
    public void onItemDamage(PlayerItemDamageEvent e) {
        if (!makingPath.remove(e.getPlayer().getUniqueId())) return;
        if (RandomUtil.getRandom().nextBoolean()) e.setCancelled(true);
    }

    public static void run() {
        for (Player player : Bukkit.getOnlinePlayers())
            updateSpeed(player);
    }

    private static void updateSpeed(Player player) {
        if (!player.isOnGround()) return;

        AttributeInstance speed = player.getAttribute(Attribute.MOVEMENT_SPEED);
        boolean boosted = speed.getModifier(SPEED_KEY) != null;
        boolean onPath = isOnSurfacePath(player);

        if (onPath && !boosted)
            speed.addTransientModifier(new AttributeModifier(SPEED_KEY, SPEED_BONUS, AttributeModifier.Operation.MULTIPLY_SCALAR_1));
        else if (!onPath && boosted)
            speed.removeModifier(SPEED_KEY);
    }

    private static boolean isOnSurfacePath(Player player) {
        World world = player.getWorld();
        if (world.getEnvironment() != World.Environment.NORMAL) return false;

        Block block = player.getLocation().subtract(0, 0.1, 0).getBlock();
        return block.getType() == Material.DIRT_PATH
                && block.getY() >= world.getHighestBlockYAt(block.getX(), block.getZ(), HeightMap.MOTION_BLOCKING_NO_LEAVES);
    }
}