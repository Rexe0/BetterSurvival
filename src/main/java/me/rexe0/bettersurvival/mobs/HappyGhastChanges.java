package me.rexe0.bettersurvival.mobs;

import org.bukkit.attribute.Attribute;
import org.bukkit.entity.HappyGhast;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;

public class HappyGhastChanges implements Listener {
    @EventHandler
    public void onSpawn(CreatureSpawnEvent e) {
        if (!(e.getEntity() instanceof HappyGhast ghast)) return;
        ghast.getAttribute(Attribute.FLYING_SPEED).setBaseValue(0.0875);
    }
}
