package me.rexe0.bettersurvival.item.fishing;

import me.rexe0.bettersurvival.BetterSurvival;
import me.rexe0.bettersurvival.item.Item;
import me.rexe0.bettersurvival.item.ItemType;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class FishFryer extends Item {
    public FishFryer() {
        super(Material.FLINT, ChatColor.GREEN+"Fish Fryer", "FISH_FRYER");
    }

    @Override
    public List<String> getLore() {
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.DARK_GRAY+"Tackle");
        lore.add(ChatColor.GRAY+"Automatically cooks any "+ChatColor.GREEN+"Green");
        lore.add(ChatColor.GRAY+"or "+ChatColor.BLUE+"Blue"+ChatColor.GRAY+" tier fish that");
        lore.add(ChatColor.GRAY+"you catch.");
        return lore;
    }

    @Override
    public ItemStack getItem() {
        ItemStack item = super.getItem();
        ItemMeta meta = item.getItemMeta();
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.addEnchant(Enchantment.PROTECTION, 1, true);
        item.setItemMeta(meta);
        return item;
    }

    public ShapedRecipe getRecipe() {
        ItemStack item = ItemType.FISH_FRYER.getItem().getItem();

        ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(BetterSurvival.getInstance(), getID()), item);
        recipe.shape(" # ", "#$#", " # ");
        recipe.setIngredient('#', RecipeChoice.exactChoice(ItemType.TUNGSTEN_CRYSTAL.getItem().getItem()));
        recipe.setIngredient('$', Material.SMOKER);
        return recipe;
    }
}
