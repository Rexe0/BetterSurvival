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

import java.util.ArrayList;
import java.util.List;

public class GoatGliders extends Item {
    public GoatGliders() {
        super(Material.LEATHER_BOOTS, ChatColor.GREEN+"Goat Gliders", "GOAT_GLIDERS");
    }

    @Override
    public ItemStack getItem() {
        ItemStack item = super.getItem();
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        meta.setColor(Color.fromRGB(0, 164, 209));
        meta.addAttributeModifier(Attribute.MOVEMENT_SPEED, new AttributeModifier(new NamespacedKey(BetterSurvival.getInstance(), "goat_gliders"), 0.2, AttributeModifier.Operation.ADD_SCALAR, EquipmentSlotGroup.FEET));
        meta.addAttributeModifier(Attribute.JUMP_STRENGTH, new AttributeModifier(new NamespacedKey(BetterSurvival.getInstance(), "goat_gliders"), 0.2, AttributeModifier.Operation.ADD_SCALAR, EquipmentSlotGroup.FEET));
        meta.addAttributeModifier(Attribute.KNOCKBACK_RESISTANCE, new AttributeModifier(new NamespacedKey(BetterSurvival.getInstance(), "goat_gliders"), 0.4, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.FEET));
        meta.setUnbreakable(true);

        item.setItemMeta(meta);
        return item;
    }


    @Override
    public List<String> getLore() {
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY+"Plays a Le Goat sound");
        lore.add(ChatColor.GRAY+"whenever you score.");
        return lore;
    }

    @Override
    public Recipe getRecipe() {
        ItemStack item = ItemType.GOAT_GLIDERS.getItem().getItem();

        ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(BetterSurvival.getInstance(), getID()), item);
        recipe.setCategory(CraftingBookCategory.EQUIPMENT);
        recipe.setGroup("BASKETBALL");
        recipe.shape("# #", "# #", "& &");
        recipe.setIngredient('#', Material.LEATHER);
        recipe.setIngredient('&', Material.PACKED_ICE);

        return recipe;
    }
}
