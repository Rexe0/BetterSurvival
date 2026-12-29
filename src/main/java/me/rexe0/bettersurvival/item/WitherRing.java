package me.rexe0.bettersurvival.item;

import me.rexe0.bettersurvival.BetterSurvival;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class WitherRing extends Item {
    public WitherRing() {
        super(Material.FLINT, ChatColor.GOLD+"Wither Ring", "WITHER_RING");
    }

    @Override
    public List<String> getLore() {
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY+"A powerful ring forged by the");
        lore.add(ChatColor.GRAY+"Primeval Wither.");
        lore.add(" ");
        lore.add(ChatColor.GRAY+"Grants extra reach while");
        lore.add(ChatColor.GRAY+"held in your offhand.");
        return lore;
    }
    @Override
    public ItemStack getItem() {
        ItemStack item = super.getItem();
        ItemMeta meta = item.getItemMeta();
        meta.addAttributeModifier(Attribute.BLOCK_INTERACTION_RANGE, new AttributeModifier(new NamespacedKey(BetterSurvival.getInstance(), "wither_ring"), 2, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.OFFHAND));
        meta.addAttributeModifier(Attribute.ENTITY_INTERACTION_RANGE, new AttributeModifier(new NamespacedKey(BetterSurvival.getInstance(), "wither_ring"), 2, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.OFFHAND));

        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.addEnchant(Enchantment.PROTECTION, 1, true);
        item.setItemMeta(meta);
        return item;
    }
}