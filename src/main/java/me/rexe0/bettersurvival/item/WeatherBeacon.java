package me.rexe0.bettersurvival.item;

import me.rexe0.bettersurvival.BetterSurvival;
import me.rexe0.bettersurvival.weather.Season;
import me.rexe0.bettersurvival.weather.SeasonListener;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;

import java.util.ArrayList;
import java.util.List;

public class WeatherBeacon extends Item {
    private static boolean onCooldown = false;

    public WeatherBeacon() {
        super(Material.COMPASS, ChatColor.GREEN+"Weather Beacon", "WEATHER_BEACON");
    }

    @Override
    public List<String> getLore() {
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY+"Right-Click to instantly clear");
        lore.add(ChatColor.GRAY+"the current weather.");
        lore.add(" ");
        lore.add(ChatColor.GRAY+"Left-Click to instantly cause");
        lore.add(ChatColor.GRAY+"it to start raining/snowing.");
        return lore;
    }

    @Override
    public boolean onRightClick(Player player) {
        if (onCooldown) return true;
        if (SeasonListener.getCurrentWeather() == SeasonListener.Weather.CLEAR) return true;
        Bukkit.getOnlinePlayers().forEach(p -> {
            p.sendMessage(ChatColor.GREEN+player.getName()+" cleared the weather using their Weather Beacon.");
            p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1, 1);
        });
        onCooldown = true;
        Bukkit.getScheduler().runTaskLater(BetterSurvival.getInstance(), () -> onCooldown = false, 1200);
        SeasonListener.setCurrentWeather(SeasonListener.Weather.CLEAR);
        return true;
    }
    @Override
    public boolean onLeftClick(Player player) {
        if (onCooldown) return true;
        if (SeasonListener.getCurrentWeather() == SeasonListener.Weather.RAIN || SeasonListener.getCurrentWeather() == SeasonListener.Weather.SNOW) return true;
        boolean isSnow = Season.getSeason() == Season.WINTER;
        Bukkit.getOnlinePlayers().forEach(p -> {
            p.sendMessage(ChatColor.GREEN+player.getName()+" has caused it to start "+(isSnow ? "snowing" : "raining")+" using their Weather Beacon.");
            p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1, 1);
        });
        onCooldown = true;
        Bukkit.getScheduler().runTaskLater(BetterSurvival.getInstance(), () -> onCooldown = false, 1200);
        SeasonListener.setCurrentWeather(isSnow ? SeasonListener.Weather.SNOW : SeasonListener.Weather.RAIN);
        return true;
    }

    @Override
    public Recipe getRecipe() {
        ItemStack item = ItemType.WEATHER_BEACON.getItem().getItem();

        ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(BetterSurvival.getInstance(), getID()), item);
        recipe.shape("&#&", "#@#", "&#&");
        recipe.setIngredient('#', RecipeChoice.exactChoice(ItemType.DRAGON_SCALE.getItem().getItem()));
        recipe.setIngredient('@', Material.NETHER_STAR);
        recipe.setIngredient('&', Material.REDSTONE_BLOCK);

        return recipe;
    }
}
