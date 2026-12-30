package me.rexe0.bettersurvival.item.fishing;

import me.rexe0.bettersurvival.BetterSurvival;
import me.rexe0.bettersurvival.fishing.ChummedWaterManager;
import me.rexe0.bettersurvival.item.Item;
import me.rexe0.bettersurvival.item.farming.Fertilizer;
import me.rexe0.bettersurvival.util.ItemDataUtil;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChumBucket extends Item {
    private int tier;
    public ChumBucket(int tier) {
        super(Material.SALMON_BUCKET, switch (tier) {
            default -> ChatColor.GREEN;
            case 2 -> ChatColor.BLUE;
            case 3 -> ChatColor.DARK_PURPLE;
            case 4 -> ChatColor.GOLD;
        }+"Chum Bucket", "CHUM_BUCKET");
        this.tier = tier;
    }

    @Override
    public ItemStack getItem() {
        ItemStack item = super.getItem();
        item.addUnsafeEnchantment(Enchantment.PROTECTION, 1);
        ItemMeta meta = item.getItemMeta();
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.addItemFlags(ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
        item.setItemMeta(meta);
        item.setItemMeta(ItemDataUtil.setIntegerValue(item, "chumTier", tier));
        return item;
    }

    @Override
    public List<String> getLore() {
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY+"Dump into a body of liquid");
        lore.add(ChatColor.GRAY+"to increase the rate at");
        lore.add(ChatColor.GRAY+"which you catch fish.");
        return lore;
    }
    @Override
    public boolean onRightClick(Player player, ItemStack item) {
        RayTraceResult result = player.rayTraceBlocks(6, FluidCollisionMode.SOURCE_ONLY);
        Block block = result == null ? null : result.getHitBlock();
        int tier = ItemDataUtil.getIntegerValue(item, "chumTier");
        ChummedWaterManager manager = BetterSurvival.getInstance().getChummedWaterManager();

        if (block != null && block.isLiquid()) {
            if (manager.place(block.getLocation(), tier).isPresent()) item.setAmount(0);
            return true;
        }

        Location target = findVoidTarget(player);
        if (target != null && manager.placeVoid(target, tier).isPresent()) {
            item.setAmount(0);
            return true;
        }
        return block != null;
    }

    private Location findVoidTarget(Player player) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection();
        if (direction.getY() >= 0) return null;

        double targetY = player.getLocation().getY() - 1;
        double distance = (targetY - eye.getY()) / direction.getY();
        if (distance > 10) return null;
        if (player.getWorld().rayTraceBlocks(eye, direction, distance) != null) return null;

        Location target = eye.add(direction.multiply(distance));
        target.setY(targetY);
        return target;
    }

    @Override
    public Map<NamespacedKey, Recipe> getRecipes() {
        Map<NamespacedKey, Recipe> recipes = new HashMap<>();

        for (int i = 1; i < 5; i++) {
            ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(BetterSurvival.getInstance(), getID()+i), new ChumBucket(i).getItem());
            recipe.shape("###", "#@#", "###");
            recipe.setIngredient('#', RecipeChoice.exactChoice((new Fertilizer(i)).getItem()));
            recipe.setIngredient('@', Material.BUCKET);
            recipe.setGroup("CHUM_BUCKET");
            recipes.put(recipe.getKey(), recipe);
        }
        return recipes;
    }
}
