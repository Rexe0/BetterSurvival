package me.rexe0.bettersurvival.fishing;

import me.rexe0.bettersurvival.item.ItemType;
import me.rexe0.bettersurvival.util.ItemDataUtil;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.Repairable;

public class DiamondListener implements Listener {

    public static ItemStack upgradeElytra(ItemStack elytra) {
        ItemMeta meta = elytra.getItemMeta();
        String name = meta.hasDisplayName() ? meta.getDisplayName() : "Elytra";
        meta.setDisplayName(ChatColor.DARK_GRAY+"✯ "+ChatColor.RESET+name);
        elytra.setItemMeta(meta);
        elytra.setItemMeta(ItemDataUtil.setStringValue(elytra, "diamondUpgrade", "true"));
        return elytra;
    }
    public static boolean isUpgraded(ItemStack item) {
        return ItemDataUtil.getStringValue(item, "diamondUpgrade").equals("true");
    }

    @EventHandler
    public void onPrepare(PrepareAnvilEvent e) {
        ItemStack item = e.getInventory().getItem(0);
        ItemStack pearl = e.getInventory().getItem(1);

        if (item == null || pearl == null) return;
        if (item.getType() != Material.ELYTRA) return;
        if (!ItemDataUtil.isItem(pearl, ItemType.BLACK_DIAMOND.getItem().getID())) return;
        if (isUpgraded(item)) {
            e.setResult(null);
            return;
        }

        e.setResult(upgradeElytra(item.clone()));
    }

    @EventHandler
    public void onWallDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player player)) return;
        if (e.getCause() != EntityDamageEvent.DamageCause.FLY_INTO_WALL) return;
        ItemStack chest = player.getEquipment().getChestplate();
        if (chest.getType() != Material.ELYTRA || !isUpgraded(chest)) return;
        e.setCancelled(true);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        Player player = (Player) e.getWhoClicked();
        if (!(e.getInventory() instanceof AnvilInventory inv)) return;
        if (e.getSlot() != 2) return;

        ItemStack result = e.getCurrentItem();
        if (result == null || result.getType().isAir()) return;

        ItemStack item = inv.getItem(0);
        ItemStack pearl = inv.getItem(1);

        if (item == null || pearl == null) return;
        if (item.getType() != Material.ELYTRA) return;
        if (!ItemDataUtil.isItem(pearl, ItemType.BLACK_DIAMOND.getItem().getID())) return;

        e.setCancelled(true);

        int cost = Math.min(15, (item.getItemMeta() instanceof Repairable repairable) ? repairable.getRepairCost()+1 : 1);

        if (cost > player.getLevel()) {
            player.sendMessage(ChatColor.RED+"You need at least "+cost+" Levels to rename this item.");
            return;
        }
        if (e.getClick().isShiftClick()) {
            if (player.getInventory().firstEmpty() == -1) return;
            player.getInventory().addItem(result.clone());
        } else {
            if (e.getCursor().getType() != Material.AIR) return;
            player.setItemOnCursor(result.clone());
        }

        player.setLevel(player.getLevel()-cost);

        inv.setItem(0, new ItemStack(Material.AIR));
        inv.setItem(2, new ItemStack(Material.AIR));

        pearl.setAmount(pearl.getAmount()-1);

        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1, 1);
        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1, 0.8f);
    }
}
