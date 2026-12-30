package me.rexe0.bettersurvival.item.fishing;

import me.rexe0.bettersurvival.fishing.TreasureDrop;
import me.rexe0.bettersurvival.item.Item;
import me.rexe0.bettersurvival.item.ItemType;
import me.rexe0.bettersurvival.util.ItemDataUtil;
import me.rexe0.bettersurvival.util.RandomUtil;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class TreasureBox extends Item {
    private final ItemType fishingRod;
    public TreasureBox(ItemType fishingRod) {
        super(Material.MAGENTA_SHULKER_BOX, ChatColor.BLUE+"Treasure Box", "TREASURE_BOX");
        this.fishingRod = fishingRod;
    }

    @Override
    public List<String> getLore() {
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY+"There may be goodies inside...");
        return lore;
    }

    @Override
    public ItemStack getItem() {
        ItemStack item = super.getItem();
        item.setItemMeta(ItemDataUtil.setStringValue(item, "fishingRodType", fishingRod != null ? fishingRod.getItem().getID() : ""));
        return item;
    }

    public boolean onBlockPlace(Player player, Block block, ItemStack item) {
        ItemType type;
        try {
            type = ItemType.valueOf(ItemDataUtil.getStringValue(item, "fishingRodType"));
        } catch (IllegalArgumentException ex) {
            type = null;
        }

        ShulkerBox box = (ShulkerBox) block.getState();
        box.setCustomName(null);
        box.update();
        for (int i = 0; i < 6; i++) {
            int index;
            do index = RandomUtil.getRandom().nextInt(27);
            while (box.getInventory().getItem(index) != null);
            box.getInventory().setItem(index, TreasureDrop.getTreasureItem(player, type, World.Environment.THE_END));
        }
        return false;
    }
}
