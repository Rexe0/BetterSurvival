package me.rexe0.bettersurvival.fishing;

import me.rexe0.bettersurvival.item.ItemType;
import me.rexe0.bettersurvival.util.ItemDataUtil;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.SmithingInventory;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Map;

public class NetheriteRodListener implements Listener {
    @EventHandler
    public void onPrepareSmithing(PrepareSmithingEvent e) {
        SmithingInventory inv = e.getInventory();
        ItemStack template = inv.getInputTemplate();
        ItemStack item = inv.getInputEquipment();
        ItemStack mineral = inv.getInputMineral();
        if (template == null || item == null || mineral == null) return;

        ItemType type = ItemDataUtil.getItemType(item);
        ItemType resultType;

        if (type == ItemType.TUNGSTEN_FISHING_ROD
                && template.getType() == Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE
                && mineral.getType() == Material.NETHERITE_INGOT) {
            resultType = ItemType.NETHERITE_FISHING_ROD;
        } else if (type == ItemType.IRIDIUM_FISHING_ROD
                && template.getType() == Material.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE
                && ItemDataUtil.getItemType(mineral) == ItemType.DRAGON_SCALE) {
            resultType = ItemType.DRAGON_FISHING_ROD;
        } else {
            return;
        }

        ItemStack result = resultType.getItem().getItem();
        if (PearlListener.isUpgraded(item))
            PearlListener.upgradeRod(result);

        ItemMeta resultMeta = result.getItemMeta();
        for (Map.Entry<Enchantment, Integer> entry : item.getItemMeta().getEnchants().entrySet()) {
            resultMeta.addEnchant(entry.getKey(), entry.getValue(), true);
        }
        result.setItemMeta(resultMeta);
        e.setResult(result);
    }
}
