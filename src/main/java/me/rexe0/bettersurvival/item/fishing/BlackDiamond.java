package me.rexe0.bettersurvival.item.fishing;

import me.rexe0.bettersurvival.item.Item;
import me.rexe0.bettersurvival.util.SkullUtil;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BlackDiamond extends Item {
    public BlackDiamond() {
        super(Material.PLAYER_HEAD, ChatColor.GOLD+"Black Diamond", "BLACK_DIAMOND");
    }

    @Override
    public List<String> getLore() {
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY+"A precious diamond that can");
        lore.add(ChatColor.GRAY+"be embedded into your elytra");
        lore.add(ChatColor.GRAY+"using an anvil.");
        lore.add(" ");
        lore.add(ChatColor.GRAY+"It prevents any damage");
        lore.add(ChatColor.GRAY+"you may take from flying");
        lore.add(ChatColor.GRAY+"into walls.");
        return lore;
    }

    @Override
    public boolean onBlockPlace(Player player, Block block, ItemStack item) {
        return true;
    }

    @Override
    public ItemStack getItem() {
        return SkullUtil.getCustomSkull(super.getItem(), "http://textures.minecraft.net/texture/19801721c771c3c4898cb7d248321d89a9087a92d3dd58163cbd4e12ed75b549"
                , UUID.fromString("88e4fdb4-a0ac-4607-97f6-0f04d7c98ec2"));
    }
}
