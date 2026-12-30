package me.rexe0.bettersurvival.item.fishing;

import me.rexe0.bettersurvival.BetterSurvival;
import me.rexe0.bettersurvival.item.Item;
import me.rexe0.bettersurvival.item.ItemType;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;

public class PlatinumIngot extends Item {
    public PlatinumIngot() {
        super(Material.IRON_INGOT, ChatColor.GREEN+"Platinum Ingot", "PLATINUM_INGOT");
    }

    @Override
    public ItemStack getItem() {
        ItemStack item = super.getItem();
        item.addUnsafeEnchantment(Enchantment.PROTECTION, 1);
        ItemMeta meta = item.getItemMeta();
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.addItemFlags(ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
        item.setItemMeta(meta);
        return item;
    }

    @Override
    public Map<NamespacedKey, Recipe> getRecipes() {
        Map<NamespacedKey, Recipe> recipes = new HashMap<>();
        recipes.put(new NamespacedKey(BetterSurvival.getInstance(), getID()), new FurnaceRecipe(new NamespacedKey(BetterSurvival.getInstance(), getID()), getItem(), RecipeChoice.exactChoice(me.rexe0.bettersurvival.item.ItemType.PLATINUM_ORE.getItem().getItem()), 20, 1200));
        recipes.put(new NamespacedKey(BetterSurvival.getInstance(), getID()+"_blasting"), new BlastingRecipe(new NamespacedKey(BetterSurvival.getInstance(), getID()+"_blasting"), getItem(), RecipeChoice.exactChoice(ItemType.PLATINUM_ORE.getItem().getItem()), 20, 600));
        return recipes;
    }
}
