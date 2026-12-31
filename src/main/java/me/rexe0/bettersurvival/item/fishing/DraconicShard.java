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

public class DraconicShard extends Item {
    public DraconicShard() {
        super(Material.PITCHER_PLANT, ChatColor.BLUE+"Draconic Shard", "DRACONIC_SHARD");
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


    public Recipe getRecipe() {
        ItemStack item = ItemType.DRACONIC_SHARD.getItem().getItem();
        ShapelessRecipe recipe = new ShapelessRecipe(new NamespacedKey(BetterSurvival.getInstance(), getID()), item);
        recipe.addIngredient(RecipeChoice.exactChoice(ItemType.IRIDIUM_SHARD.getItem().getItem()));
        recipe.addIngredient(RecipeChoice.exactChoice(ItemType.IRIDIUM_SHARD.getItem().getItem()));
        recipe.addIngredient(RecipeChoice.exactChoice(ItemType.IRIDIUM_SHARD.getItem().getItem()));
        recipe.addIngredient(RecipeChoice.exactChoice(ItemType.DRAGON_SCALE.getItem().getItem()));
        recipe.addIngredient(RecipeChoice.exactChoice(ItemType.DRAGON_SCALE.getItem().getItem()));
        recipe.addIngredient(RecipeChoice.exactChoice(ItemType.DRAGON_SCALE.getItem().getItem()));
        return recipe;
    }
}
