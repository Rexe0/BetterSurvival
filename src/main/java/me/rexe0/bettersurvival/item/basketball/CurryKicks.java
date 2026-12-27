package me.rexe0.bettersurvival.item.basketball;

import me.rexe0.bettersurvival.BetterSurvival;
import me.rexe0.bettersurvival.item.Item;
import me.rexe0.bettersurvival.item.ItemType;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.recipe.CraftingBookCategory;

import java.util.ArrayList;
import java.util.List;

public class CurryKicks extends Item {
    public CurryKicks() {
        super(Material.LEATHER_BOOTS, ChatColor.GREEN+"Curry Kicks", "CURRY_KICKS");
    }

    @Override
    public ItemStack getItem() {
        ItemStack item = super.getItem();
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        meta.setColor(Color.fromRGB(235, 155, 52));
        meta.setUnbreakable(true);

        item.setItemMeta(meta);
        return item;
    }


    @Override
    public List<String> getLore() {
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY+"Crouching after dribbling");
        lore.add(ChatColor.GRAY+"repels close players.");
        return lore;
    }

    @Override
    public Recipe getRecipe() {
        ItemStack item = ItemType.CURRY_KICKS.getItem().getItem();

        ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(BetterSurvival.getInstance(), getID()), item);
        recipe.setCategory(CraftingBookCategory.EQUIPMENT);
        recipe.setGroup("BASKETBALL");
        recipe.shape("# #", "# #", "& &");
        recipe.setIngredient('#', Material.LEATHER);
        recipe.setIngredient('&', Material.SLIME_BALL);

        return recipe;
    }
}
