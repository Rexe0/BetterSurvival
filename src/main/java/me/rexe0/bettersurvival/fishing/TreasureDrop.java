package me.rexe0.bettersurvival.fishing;

import me.rexe0.bettersurvival.BetterSurvival;
import me.rexe0.bettersurvival.item.ItemType;
import me.rexe0.bettersurvival.item.fishing.BlackDiamond;
import me.rexe0.bettersurvival.item.fishing.GleamingPearl;
import me.rexe0.bettersurvival.item.fishing.Magnet;
import me.rexe0.bettersurvival.item.fishing.StridersJewel;
import me.rexe0.bettersurvival.util.RandomUtil;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.KnowledgeBookMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TreasureDrop {
    private final ItemStack item;
    private final int minAmount;
    private final int maxAmount;
    private int weight;

    public TreasureDrop(ItemStack item, int minAmount, int maxAmount, int weight) {
        this.item = item;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
        this.weight = weight;
    }

    public ItemStack getItem() {
        return item;
    }

    public int getMinAmount() {
        return minAmount;
    }

    public int getMaxAmount() {
        return maxAmount;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }



    public static List<TreasureDrop> getTreasureDrops(ItemType fishingRod, World.Environment environment) {
        List<TreasureDrop> drops = new ArrayList<>();
        switch (environment) {
            case NETHER -> {
                drops.add(new TreasureDrop(new ItemStack(Material.QUARTZ), 4, 16, 12));
                drops.add(new TreasureDrop(new ItemStack(Material.GOLD_NUGGET), 5, 27, 11));
                drops.add(new TreasureDrop(new ItemStack(Material.GOLD_INGOT), 1, 4, 11));
                drops.add(new TreasureDrop(new ItemStack(Material.GOLDEN_CARROT), 2, 4, 9));
                drops.add(new TreasureDrop(new ItemStack(ItemType.TUNGSTEN_CLUMP.getItem().getItem()), 4, 9, 6));
                drops.add(new TreasureDrop(getFireResistancePotion(), 1, 1, 4));
                drops.add(new TreasureDrop(new ItemStack(Material.GOLD_BLOCK), 1, 2, 4));
                drops.add(new TreasureDrop(new ItemStack(Material.DRIED_GHAST), 1, 1, 3));
                drops.add(new TreasureDrop(new ItemStack(Material.SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE), 1, 1, 3));
                drops.add(new TreasureDrop(new ItemStack(Material.BOOK).enchantWithLevels(45, false, new Random()), 1, 1, 2)); // Lvl 45 Book
                drops.add(new TreasureDrop(getMendingBook(), 1, 1, 1)); // Mending Book

                int level = 0;

                if (fishingRod != null) level = switch (fishingRod) {
                    case OBSIDIAN_FISHING_ROD -> 1;
                    case TUNGSTEN_FISHING_ROD -> 2;
                    case NETHERITE_FISHING_ROD -> 3;
                    default -> 0;
                };
                for (TreasureDrop drop : drops)
                    drop.weight += level - 1;
                if (level >= 2) {
                    drops.add(new TreasureDrop(new ItemStack(Material.ANCIENT_DEBRIS), 1, 3, 2));
                    drops.add(new TreasureDrop(new ItemStack(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE), 1, 1, 1));
                }

                if (level >= 3) {
                    // Make the Strider Jewel rarer
                    for (TreasureDrop drop : drops)
                        drop.weight *= 2;

                    drops.add(new TreasureDrop(new StridersJewel().getItem(), 1, 1, 1));
                }
            }
            case THE_END -> {
                drops.add(new TreasureDrop(new ItemStack(Material.ENDER_PEARL), 3, 9, 13));
                drops.add(new TreasureDrop(new ItemStack(Material.FIREWORK_ROCKET), 2, 4, 12));
                drops.add(new TreasureDrop(new ItemStack(Material.DIAMOND), 1, 1, 9));
                drops.add(new TreasureDrop(new ItemStack(ItemType.IRIDIUM_CHUNK.getItem().getItem()), 1, 1, 5));
                drops.add(new TreasureDrop(getSlowFallPotion(), 1, 1, 4));
                drops.add(new TreasureDrop(new ItemStack(Material.END_CRYSTAL), 1, 1, 4));
                drops.add(new TreasureDrop(new ItemStack(Material.DRAGON_BREATH), 1, 1, 3));
                drops.add(new TreasureDrop(new ItemStack(Material.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE), 1, 1, 3));
                drops.add(new TreasureDrop(new ItemStack(Material.DIAMOND_BLOCK), 1, 2, 2));
                drops.add(new TreasureDrop(new ItemStack(Material.BOOK).enchantWithLevels(39, true, new Random()), 1, 1, 1)); // Lvl 39 Book with Treasure Enchants

                int level = 0;

                if (fishingRod != null) level = switch (fishingRod) {
                    case ENDSTONE_FISHING_ROD -> 1;
                    case IRIDIUM_FISHING_ROD -> 2;
                    case DRAGON_FISHING_ROD -> 3;
                    default -> 0;
                };
                for (TreasureDrop drop : drops)
                    drop.weight += level - 1;
                if (level >= 2) {
                    // Make the Black Diamond and Elytra rarer
                    for (TreasureDrop drop : drops)
                        drop.weight *= 2;
                    drops.add(new TreasureDrop(getBrokenElytra(), 1, 1, 1));

                    if (level >= 3) {
                        drops.add(new TreasureDrop(new BlackDiamond().getItem(), 1, 1, 1));
                    }
                }

            }
            default -> {
                drops.add(new TreasureDrop(ItemType.BAIT.getItem().getItem(), 3, 7, 14));
                drops.add(new TreasureDrop(new ItemStack(Material.RAW_IRON), 2, 6, 14));
                drops.add(new TreasureDrop(new ItemStack(Material.RAW_GOLD), 1, 3, 10));
                drops.add(new TreasureDrop(new ItemStack(Material.NAUTILUS_SHELL), 1, 2, 10));
                drops.add(new TreasureDrop(new ItemStack(Material.PRISMARINE_CRYSTALS), 3, 7, 7));
                drops.add(new TreasureDrop(new ItemStack(ItemType.PLATINUM_ORE.getItem().getItem()), 1, 1, 6));
                drops.add(new TreasureDrop(getWaterBreathingPotion(), 1, 1, 5));
                drops.add(new TreasureDrop(new ItemStack(Material.HEART_OF_THE_SEA), 1, 1, 4));
                drops.add(new TreasureDrop(new ItemStack(Material.DIAMOND), 1, 3, 2));
                drops.add(new TreasureDrop(new ItemStack(Material.BOOK).enchantWithLevels(30, false, new Random()), 1, 1, 2)); // Lvl 30 Book
                drops.add(new TreasureDrop(new ItemStack(Material.TRIDENT), 1, 1, 1));

                int level = 0;

                if (fishingRod != null) level = switch (fishingRod) {
                    case COPPER_FISHING_ROD -> 1;
                    case PLATINUM_FISHING_ROD -> 2;
                    case RESONANT_FISHING_ROD -> 3;
                    default -> 0;
                };
                for (TreasureDrop drop : drops)
                    drop.weight += level - 1;

                if (level >= 1) {
                    drops.add(new TreasureDrop(new ItemStack(Material.PRISMARINE_SHARD), 1, 4, 6));
                    drops.add(new TreasureDrop(new Magnet().getItem(), 1, 4, 5));
                }
                if (level >= 2)
                    drops.add(new TreasureDrop(new ItemStack(Material.COAST_ARMOR_TRIM_SMITHING_TEMPLATE), 1, 1, 3));
                if (level >= 3) {
                    // Make the Gleaming Pearl rarer
                    for (TreasureDrop drop : drops)
                        drop.weight *= 2;

                    drops.add(new TreasureDrop(new GleamingPearl().getItem(), 1, 1, 1));
                }
            }
        }
        return drops;
    }
    private static ItemStack getWaterBreathingPotion() {
        ItemStack item = new ItemStack(Material.POTION);
        PotionMeta meta = (PotionMeta) item.getItemMeta();
        meta.setBasePotionType(PotionType.WATER_BREATHING);
        item.setItemMeta(meta);
        return item;
    }
    private static ItemStack getFireResistancePotion() {
        ItemStack item = new ItemStack(Material.POTION);
        PotionMeta meta = (PotionMeta) item.getItemMeta();
        meta.setBasePotionType(PotionType.FIRE_RESISTANCE);
        item.setItemMeta(meta);
        return item;
    }
    private static ItemStack getSlowFallPotion() {
        ItemStack item = new ItemStack(Material.POTION);
        PotionMeta meta = (PotionMeta) item.getItemMeta();
        meta.setBasePotionType(PotionType.SLOW_FALLING);
        item.setItemMeta(meta);
        return item;
    }
    private static ItemStack getMendingBook() {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        EnchantmentStorageMeta meta = (EnchantmentStorageMeta) book.getItemMeta();
        meta.addStoredEnchant(Enchantment.MENDING, 1, false);
        book.setItemMeta(meta);
        return book;
    }
    private static ItemStack getBrokenElytra() {
        ItemStack item = new ItemStack(Material.ELYTRA);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setDamage(Material.ELYTRA.getMaxDurability()-1);
        item.setItemMeta(meta);
        return item;
    }


    public static ItemStack getTreasureItem(Player player, ItemType fishingRod, World.Environment environment) {
        if (player != null && !player.getDiscoveredRecipes().contains(new NamespacedKey(BetterSurvival.getInstance(), ItemType.RESONANT_FISHING_ROD.getItem().getID()))
                && RandomUtil.getRandom().nextInt(0, 20) == 0) {
            ItemStack item = new ItemStack(Material.KNOWLEDGE_BOOK);
            KnowledgeBookMeta meta = (KnowledgeBookMeta) item.getItemMeta();
            meta.setDisplayName(ChatColor.DARK_AQUA+"Lost Fisherman Knowledge");

            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY+"Right Click to learn crafting");
            lore.add(ChatColor.GRAY+"recipes related to fishing.");
            meta.setLore(lore);

            meta.addRecipe(new NamespacedKey(BetterSurvival.getInstance(), ItemType.COPPER_FISHING_ROD.getItem().getID()));
            meta.addRecipe(new NamespacedKey(BetterSurvival.getInstance(), ItemType.PLATINUM_FISHING_ROD.getItem().getID()));
            meta.addRecipe(new NamespacedKey(BetterSurvival.getInstance(), ItemType.RESONANT_FISHING_ROD.getItem().getID()));
            meta.addRecipe(new NamespacedKey(BetterSurvival.getInstance(), ItemType.RESONANT_INGOT.getItem().getID()));
            meta.addRecipe(new NamespacedKey(BetterSurvival.getInstance(), ItemType.DULL_LURE.getItem().getID()));
            meta.addRecipe(new NamespacedKey(BetterSurvival.getInstance(), ItemType.SHINY_LURE.getItem().getID()));
            meta.addRecipe(new NamespacedKey(BetterSurvival.getInstance(), ItemType.MAGNET.getItem().getID()));
            meta.addRecipe(new NamespacedKey(BetterSurvival.getInstance(), ItemType.PREMIUM_BAIT.getItem().getID()));
            meta.addRecipe(new NamespacedKey(BetterSurvival.getInstance(), ItemType.FISH_FRYER.getItem().getID()));

            meta.addRecipe(new NamespacedKey(BetterSurvival.getInstance(), ItemType.OBSIDIAN_FISHING_ROD.getItem().getID()));
            meta.addRecipe(new NamespacedKey(BetterSurvival.getInstance(), ItemType.TUNGSTEN_CRYSTAL.getItem().getID()));
            meta.addRecipe(new NamespacedKey(BetterSurvival.getInstance(), ItemType.TUNGSTEN_FISHING_ROD.getItem().getID()));

            meta.addRecipe(new NamespacedKey(BetterSurvival.getInstance(), ItemType.ENDSTONE_FISHING_ROD.getItem().getID()));
            meta.addRecipe(new NamespacedKey(BetterSurvival.getInstance(), ItemType.IRIDIUM_FISHING_ROD.getItem().getID()));
            item.setItemMeta(meta);
            return item;
        }
        List<TreasureDrop> drops = getTreasureDrops(fishingRod, environment);

        int totalWeight = 0;
        for (TreasureDrop drop : drops)
            totalWeight += drop.getWeight();

        int idx = 0;
        for (double r = Math.random() * totalWeight; idx < drops.size() - 1; ++idx) {
            r -= drops.get(idx).getWeight();
            if (r <= 0.0) break;
        }

        TreasureDrop drop = drops.get(idx);

        ItemStack item = drop.getItem();
        item.setAmount(RandomUtil.getRandom().nextInt(drop.getMinAmount(), drop.getMaxAmount()+1));
        return item;
    }

}
