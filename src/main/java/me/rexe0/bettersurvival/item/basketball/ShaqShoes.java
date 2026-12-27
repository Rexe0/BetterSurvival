package me.rexe0.bettersurvival.item.basketball;

import me.rexe0.bettersurvival.BetterSurvival;
import me.rexe0.bettersurvival.item.Item;
import me.rexe0.bettersurvival.item.ItemType;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.recipe.CraftingBookCategory;

public class ShaqShoes extends Item {
    public ShaqShoes() {
        super(Material.LEATHER_BOOTS, ChatColor.GREEN+"Shaq Shoes", "SHAQ_SHOES");
    }

    @Override
    public ItemStack getItem() {
        ItemStack item = super.getItem();
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        meta.setColor(Color.fromRGB(148, 0, 52));
        meta.addAttributeModifier(Attribute.SCALE, new AttributeModifier(new NamespacedKey(BetterSurvival.getInstance(), "shaq_shoes"), 0.5, AttributeModifier.Operation.ADD_SCALAR, EquipmentSlotGroup.FEET));
        meta.addAttributeModifier(Attribute.JUMP_STRENGTH, new AttributeModifier(new NamespacedKey(BetterSurvival.getInstance(), "shaq_shoes"), 0.5, AttributeModifier.Operation.ADD_SCALAR, EquipmentSlotGroup.FEET));
        meta.setUnbreakable(true);

        item.setItemMeta(meta);
        return item;
    }


    @Override
    public Recipe getRecipe() {
        ItemStack item = ItemType.SHAQ_SHOES.getItem().getItem();

        ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(BetterSurvival.getInstance(), getID()), item);
        recipe.setCategory(CraftingBookCategory.EQUIPMENT);
        recipe.setGroup("BASKETBALL");
        recipe.shape("# #", "# #", "& &");
        recipe.setIngredient('#', Material.LEATHER);
        recipe.setIngredient('&', Material.COOKED_BEEF);

        return recipe;
    }
}
