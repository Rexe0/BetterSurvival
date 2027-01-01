package me.rexe0.bettersurvival.mobs;

import me.rexe0.bettersurvival.BetterSurvival;
import me.rexe0.bettersurvival.item.ItemType;
import me.rexe0.bettersurvival.util.EntityDataUtil;
import me.rexe0.bettersurvival.util.ItemDataUtil;
import me.rexe0.bettersurvival.util.RandomUtil;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class EnderDragonChanges implements Listener {
    @EventHandler
    public void onExplosionDamage(EntityDamageEvent e) {
        if (e.getCause() != EntityDamageEvent.DamageCause.BLOCK_EXPLOSION) return;
        if (!(e.getEntity() instanceof EnderDragon)) return;
        // Reduce block explosion damage by 80% to Ender Dragon - Prevents Bed Cheese
        e.setDamage(e.getDamage()*0.2f);
    }
    @EventHandler
    public void onDeath(EntityDeathEvent e) {
        if (e.getEntityType() != EntityType.ENDER_DRAGON) return;
        if (e.getEntity().getWorld().getEnvironment() != World.Environment.THE_END) return;
        boolean hasBeenKilled = e.getEntity().getWorld().getEnderDragonBattle().hasBeenPreviouslyKilled();

        ItemStack item = ItemType.DRAGON_SCALE.getItem().getItem();

        item.setAmount(hasBeenKilled ? RandomUtil.getRandom().nextInt(2, 4) : 2);
        Item itemEntity = e.getEntity().getWorld().dropItemNaturally(e.getEntity().getLocation(), item);
        itemEntity.setHealth(100000);
        itemEntity.setUnlimitedLifetime(true);
        Bukkit.getScoreboardManager().getMainScoreboard().getTeam(ChatColor.LIGHT_PURPLE.name()).addEntry(itemEntity.getUniqueId()+"");
        itemEntity.setGlowing(true);
    }

    private static final NamespacedKey WEATHER_BEACON_KEY = new NamespacedKey(BetterSurvival.getInstance(), ItemType.WEATHER_BEACON.name());
    @EventHandler
    public void onPickupItem(EntityPickupItemEvent e) {
        if (!(e.getEntity() instanceof Player player)) return;
        if (!ItemDataUtil.isItem(e.getItem().getItemStack(), ItemType.DRAGON_SCALE.name())) return;
        if (player.hasDiscoveredRecipe(WEATHER_BEACON_KEY)) return;

        // Upon picking up a dragon scale, the player will learn the Weather Beacon crafting recipe
        player.discoverRecipe(WEATHER_BEACON_KEY);
    }

    @EventHandler (priority = EventPriority.HIGHEST)
    public void onDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof EnderDragon dragon)) return;
        if (e.isCancelled()) return;
        if (dragon.getHealth()-e.getFinalDamage() > 0) return;
        if (inSecondPhase(dragon)) return;

        e.setCancelled(true);

        if (!inTransitionPhase(dragon))
            startSecondPhase(dragon);
    }

    public static boolean inSecondPhase(EnderDragon dragon) {
        return EntityDataUtil.getIntegerValue(dragon, "dragonPhase") == 2;
    }
    private boolean inTransitionPhase(EnderDragon dragon) {
        return EntityDataUtil.getIntegerValue(dragon, "dragonPhase") == 1;
    }

    private void startSecondPhase(EnderDragon dragon) {
        if (dragon.getPhase() == EnderDragon.Phase.BREATH_ATTACK || dragon.getPhase() == EnderDragon.Phase.SEARCH_FOR_BREATH_ATTACK_TARGET)
            dragon.setPhase(EnderDragon.Phase.LEAVE_PORTAL);
        dragon.getAttribute(Attribute.ARMOR).setBaseValue(20);
        dragon.getAttribute(Attribute.ARMOR_TOUGHNESS).setBaseValue(5);
        EntityDataUtil.setIntegerValue(dragon, "dragonPhase", 1);
        new BukkitRunnable() {
            private int i = 0;
            @Override
            public void run() {
                if (i == 200) {
                    getPlayersInRange(dragon).forEach(p ->
                            p.playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 2, 1));

                    EntityDataUtil.setIntegerValue(dragon, "dragonPhase", 2);
                    cancel();
                    return;
                }

                Location location = dragon.getWorld().getHighestBlockAt(RandomUtil.getRandom().nextInt(-80, 80),
                        RandomUtil.getRandom().nextInt(-80, 80)).getLocation();
                location.getWorld().strikeLightning(location);

                double maxHealth = dragon.getAttribute(Attribute.MAX_HEALTH).getValue();
                dragon.setHealth(Math.min(maxHealth, dragon.getHealth()+maxHealth/200));

                i++;
            }
        }.runTaskTimer(BetterSurvival.getInstance(), 1, 1);
    }

    private List<Player> getPlayersInRange(EnderDragon dragon) {
        return dragon.getWorld().getPlayers().stream()
                .filter(p -> p.getLocation().distanceSquared(dragon.getLocation()) < 40000)
                .toList();
    }
}
