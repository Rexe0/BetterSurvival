package me.rexe0.bettersurvival.fishing;

import me.rexe0.bettersurvival.BetterSurvival;
import me.rexe0.bettersurvival.item.ItemType;
import me.rexe0.bettersurvival.item.fishing.*;
import me.rexe0.bettersurvival.util.EntityDataUtil;
import me.rexe0.bettersurvival.util.ItemDataUtil;
import me.rexe0.bettersurvival.util.RandomUtil;
import me.rexe0.bettersurvival.weather.Season;
import me.rexe0.bettersurvival.weather.SeasonListener;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import org.bukkit.*;
import org.bukkit.block.Biome;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftFishHook;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.stream.Collectors;

public class CatchListener implements Listener {
    public static final Map<UUID, FishingMinigame> minigameMap = new HashMap<>();

    private static final ChatColor[] fishColors = new ChatColor[]{
            ChatColor.GREEN, ChatColor.BLUE, ChatColor.DARK_PURPLE, ChatColor.GOLD
    };
    @EventHandler
    public void onLure(PlayerFishEvent e) {
        if (e.getState() != PlayerFishEvent.State.LURED) return;
        // Prevents another fish biting the hook when in minigame
        if (minigameMap.containsKey(e.getPlayer().getUniqueId()))
            e.setCancelled(true);
    }
    @EventHandler
    public void onFish(PlayerFishEvent e) {
        if (e.getState() != PlayerFishEvent.State.FISHING) return;
        Player player = e.getPlayer();
        ItemStack fishingRod = e.getHand() == EquipmentSlot.HAND
                ? player.getEquipment().getItemInMainHand() : player.getEquipment().getItemInOffHand();
        ItemType rodType = ItemDataUtil.getItemType(fishingRod);

        FishingHook hook = ((CraftFishHook)e.getHook()).getHandle();
        boolean isLavaFishing = false;
        boolean isVoidFishing = false;
        if (rodType != null) {
            if (rodType.canFishInLava()) {
                hook.remove(Entity.RemovalReason.DISCARDED);
                hook = new LavaHook(((CraftPlayer) player).getHandle(), hook.level(), 0, 0);

                Projectile.spawnProjectile(hook, ((CraftWorld) player.getWorld()).getHandle(), CraftItemStack.asNMSCopy(fishingRod));
                ((CraftPlayer) player).getHandle().fishing = hook;
                hook.addTag("lavaHook");
                isLavaFishing = true;
            }
            if (rodType.canFishInVoid()) {

                hook.remove(Entity.RemovalReason.DISCARDED);
                hook = new VoidHook(((CraftPlayer) player).getHandle(), hook.level(), 0, 0);

                Projectile.spawnProjectile(hook, ((CraftWorld) player.getWorld()).getHandle(), CraftItemStack.asNMSCopy(fishingRod));
                ((CraftPlayer) player).getHandle().fishing = hook;
                if (player.getWorld().getEnvironment() == World.Environment.THE_END) {
                    isVoidFishing = true;
                    hook.addTag("voidHook");
                }
            }
        }
        boolean isNether = isLavaFishing && player.getWorld().getEnvironment() == World.Environment.NETHER && player.getLocation().getY() < 128;
        FishHook bukkitHook = (FishHook) hook.getBukkitEntity();


        int min = 100;
        int max = 600;
        if (rodType != null) {
            min = switch (rodType) {
                case ENDSTONE_FISHING_ROD -> 140;
                case OBSIDIAN_FISHING_ROD,IRIDIUM_FISHING_ROD -> 120;
                case TUNGSTEN_FISHING_ROD,DRAGON_FISHING_ROD -> 110;
                case NETHERITE_FISHING_ROD -> 90;
                case COPPER_FISHING_ROD -> 75;
                case PLATINUM_FISHING_ROD -> 50;
                case RESONANT_FISHING_ROD -> 25;
                default -> 100;
            };

            max = switch (rodType) {
                case COPPER_FISHING_ROD,TUNGSTEN_FISHING_ROD,IRIDIUM_FISHING_ROD -> 550;
                case PLATINUM_FISHING_ROD,NETHERITE_FISHING_ROD,DRAGON_FISHING_ROD -> 500;
                case RESONANT_FISHING_ROD -> 400;
                default -> 600;
            };

            Set<ItemType> tackle = new HashSet<>();
            int tackleLimit = player.getScoreboardTags().contains("upgradedFishingRig") ? 2 : 1;
            ItemType bait = null;

            // Check for tackle in the player's inventory
            if (rodType.canUseTackle())
                for (ItemStack itemStack : player.getInventory().getContents()) {
                    ItemType type = ItemDataUtil.getItemType(itemStack);
                    if (type != null && type.isTackle()) {
                        tackle.add(type);
                        if (type.isBait()) // If it's a lure, set the bait as the tackle as well
                            bait = type;
                        if (tackle.size() == tackleLimit) break;
                    }
                }

            // Check for bait in the player's inventory and reduce its amount by 1
            if (bait == null) {
                for (ItemStack itemStack : player.getInventory().getContents()) {
                    ItemType type = ItemDataUtil.getItemType(itemStack);
                    if (type != null && type.isBait()) {
                        if (type.isTackle()) continue; // Ignore lures because their logic is calculated beforehand
                        bait = type;
                        itemStack.setAmount(itemStack.getAmount() - 1);
                        break;
                    }
                }
            }

            if (bait != null && rodType.canUseBait()) {
                double multiplier = bait.getBaitMultiplier();
                min *= multiplier;
                max *= multiplier;

                EntityDataUtil.setStringValue(bukkitHook, "baitType", bait.name());
            }

            if (!tackle.isEmpty()) {
                if (tackle.contains(ItemType.LEAD_SINKER)) {
                    min += 150;
                    max += 150;
                }

                EntityDataUtil.setStringValue(bukkitHook, "tackleType", tackle.stream()
                        .map(Enum::toString)
                        .collect(Collectors.joining(",")));
            }



            String actionBar = ChatColor.BLUE+" | ";
            if (bait != null) actionBar = bait.getItem().getName() + actionBar;
            if (!tackle.isEmpty()) {
                actionBar = actionBar + tackle.stream()
                        .map(t -> t.getItem().getName())
                        .collect(Collectors.joining(ChatColor.BLUE+" | "));
            }
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(actionBar));
        }

        // If its raining, reduce fishing time by 10%
        SeasonListener.Weather weather = SeasonListener.getCurrentWeather();
        if (weather == SeasonListener.Weather.RAIN
                || weather == SeasonListener.Weather.STORM
                || weather == SeasonListener.Weather.TEMPEST
                || ((isNether || isVoidFishing) && (weather == SeasonListener.Weather.SNOW || weather == SeasonListener.Weather.BLIZZARD))) {
            min *= 0.9;
            max *= 0.9;
        }

        if (fishingRod.containsEnchantment(Enchantment.LURE)) {
            min *= 1 - (fishingRod.getEnchantmentLevel(Enchantment.LURE) * 0.1);
            max *= 1 - (fishingRod.getEnchantmentLevel(Enchantment.LURE) * 0.1);
        }

        bukkitHook.setMinWaitTime(Math.max(0, min));
        bukkitHook.setMaxWaitTime(max);

        EntityDataUtil.setIntegerValue(bukkitHook, "luckLevel", fishingRod.getEnchantmentLevel(Enchantment.LUCK_OF_THE_SEA));

        hook.applyLure = false;
        hook.rainInfluenced = false;
    }


    @EventHandler
    public void onCatch(PlayerFishEvent e) {
        if (e.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;
        if (minigameMap.containsKey(e.getPlayer().getUniqueId())) return;
        if (!(e.getCaught() instanceof Item item)) return;
        Player player = e.getPlayer();
        FishHook hook = e.getHook();

        boolean isLavaFishing = hook.getScoreboardTags().contains("lavaHook");

        World.Environment environment = World.Environment.NORMAL;
        if (player.getWorld().getEnvironment() == World.Environment.NETHER && isLavaFishing && player.getLocation().getY() < 128)
            environment = World.Environment.NETHER;
        else if (hook.getScoreboardTags().contains("voidHook"))
            environment = World.Environment.THE_END;

        ItemStack fishingRod = e.getHand() == EquipmentSlot.HAND
                ? player.getEquipment().getItemInMainHand() : player.getEquipment().getItemInOffHand();
        ItemType rodType = ItemDataUtil.getItemType(fishingRod);

        ItemType bait;
        try {
            bait = ItemType.valueOf(EntityDataUtil.getStringValue(hook, "baitType"));
        } catch (IllegalArgumentException ex) {
            bait = null;
        }

        Set<ItemType> tackle = new HashSet<>();
        String tackleString = EntityDataUtil.getStringValue(hook, "tackleType");
        for (String str : tackleString.split(",")) {
            try {
                tackle.add(ItemType.valueOf(str));
            } catch (IllegalArgumentException ex) {

            }
        }

        List<BiomeGroup> biomes = new ArrayList<>();

        if (hook.getLocation().getY() < 20 && environment == World.Environment.NORMAL) biomes.add(BiomeGroup.CAVERNS);
        else {
            for (BiomeGroup group : BiomeGroup.values()) {
                for (Biome bio : group.getBiomes())
                    if (bio == hook.getLocation().getBlock().getBiome())
                        biomes.add(group);
            }
            if (biomes.isEmpty()) biomes.add(isLavaFishing ? BiomeGroup.LAVA : BiomeGroup.FOREST);
        }

        // Treasure
        double treasureChance = bait == ItemType.MAGNET ? 0.2 : 0.1;
        treasureChance += EntityDataUtil.getIntegerValue(hook, "luckLevel")*0.033;
        if (tackle.contains(ItemType.VIBRANT_BOBBER)) treasureChance *= 0.5;
        if (tackle.contains(ItemType.GOLD_BOBBER)) treasureChance += 0.05;

        if (environment == World.Environment.THE_END) {
            World world = hook.getWorld();
            if (!world.getEnderDragonBattle().hasBeenPreviouslyKilled())
                treasureChance = 0;
        }

        ItemStack treasureItem = getTreasure(rodType, environment);
        boolean caughtTreasure = Math.random() < treasureChance;

        int fishingLevel = EntityDataUtil.getIntegerValue(player, "upgradeLevel.FISHING");
        boolean isDoubleTreasure = Math.random() < fishingLevel*0.08;

        // Fish
        Fish.FishType fishType = getCatch(biomes, bait, tackle);

        FishingMinigame.Difficulty difficulty = null;
        if (fishType.getName().startsWith(ChatColor.BLUE+"")) difficulty = FishingMinigame.Difficulty.EASY;
        else if (fishType.getName().startsWith(ChatColor.DARK_PURPLE+"")) difficulty = FishingMinigame.Difficulty.MEDIUM;
        else if (fishType.getName().startsWith(ChatColor.GOLD+"")) difficulty = FishingMinigame.Difficulty.HARD;

        Fish fish = new Fish(fishType);

        double addedWeight = 0;
        if (tackle.contains(ItemType.LEAD_SINKER))
            addedWeight += 3;
        if (tackle.contains(ItemType.STEEL_SINKER)) {
            Material fluid = isLavaFishing ? Material.LAVA : Material.WATER;
            int depth = 0;
            Location loc = hook.getLocation();
            for (int y = loc.getBlockY()-1; y > -64; y--) {
                if (hook.getWorld().getType(loc.getBlockX(), y, loc.getBlockZ()) != fluid) {
                    if (hook.getWorld().getBlockAt(loc.getBlockX(), y, loc.getBlockZ()).getBlockData() instanceof Waterlogged waterlogged)
                        if (!waterlogged.isWaterlogged()) break;
                        else break;
                }
                depth++;
            }
            addedWeight += Math.min(6, depth/7d); // Max increase of 6 lbs at 42 blocks depth
        }
        if (addedWeight > fishType.getMaximumWeight()) addedWeight = fishType.getMaximumWeight(); // Cap fish weight increase at double
        fish.addWeight(addedWeight);

        // Fishing in the end eats hunger quickly
        if (environment == World.Environment.THE_END)
            player.setFoodLevel(Math.max(0, player.getFoodLevel()-1));

        if (difficulty != null) {
            List<ItemStack> drops = new ArrayList<>();
            drops.add(fish.getItem());
            if (caughtTreasure) {
                for (int i = 0; i < (isDoubleTreasure ? 2 : 1); i++) {
                    drops.add(treasureItem.clone());
                }
            }
            FishingMinigame minigame = new FishingMinigame(player, hook, fishType, drops, difficulty, caughtTreasure, environment);
            minigame.setTackle(tackle);
            minigame.getRunnable().runTaskTimer(BetterSurvival.getInstance(), 0, 1);
            minigameMap.put(player.getUniqueId(), minigame);

            e.setCancelled(true);
            return;
        }
        ItemStack itemstack = fish.getItem();
        if (tackle.contains(ItemType.FISH_FRYER) && (fishType.getName().startsWith(ChatColor.GREEN+"") || fishType.getName().startsWith(ChatColor.BLUE+""))) {
            switch (itemstack.getType()) {
                case COD -> itemstack = new ItemStack(Material.COOKED_COD);
                case SALMON -> itemstack = new ItemStack(Material.COOKED_SALMON);
                case KELP -> itemstack = new ItemStack(Material.DRIED_KELP);
            }
        }

        item.setItemStack(itemstack);
        item.setHealth(50);
        ((FishCodex)ItemType.FISH_CODEX.getItem()).onCatch(player, fishType);
        applyGlow(item);

        if (caughtTreasure)
            // Run it a tick later so that the item spawned has the same velocity as the caught fish
            Bukkit.getScheduler().runTaskLater(BetterSurvival.getInstance(), () -> {
                for (int i = 0; i < (isDoubleTreasure ? 2 : 1); i++) {
                    Item treasure = player.getWorld().dropItem(item.getLocation(), treasureItem);
                    treasure.setVelocity(item.getVelocity());
                    treasure.setOwner(player.getUniqueId());
                    treasure.setPickupDelay(0);
                    treasure.setHealth(50);
                }

                player.playSound(player.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, 1, 2);
                String message = ChatColor.GREEN+"You managed to pull up some additional treasure.";
                if (isDoubleTreasure)
                    message = ChatColor.GOLD+""+ChatColor.MAGIC+"I "+message+ChatColor.GOLD+ChatColor.MAGIC+" I";
                player.sendMessage(message);
            }, 1);


        // Nether Mob Spawning - Chance to spawn hostile mob when fishing in nether
        if (environment == World.Environment.NETHER) {
            double chance = 0.2;
            if (tackle.contains(ItemType.BATTLE_BOBBER)) chance = 0.5;
            if (tackle.contains(ItemType.CALMING_BOBBER)) chance *= 0.5;

            if (Math.random() < chance) {
                e.setExpToDrop(e.getExpToDrop()+15);
                // Run it a tick later so that the mobs spawned has the same velocity as the caught fish
                Bukkit.getScheduler().runTaskLater(BetterSurvival.getInstance(), () -> {
                    spawnNetherMobs(item.getLocation(), rodType, item.getVelocity().clone().multiply(2f));

                    player.playSound(player.getLocation(), Sound.BLOCK_TRIAL_SPAWNER_SPAWN_MOB, 0.3f, 1.1f);
                    player.playSound(player.getLocation(), Sound.BLOCK_VAULT_ACTIVATE, 0.3f, 1f);
                    String message = ChatColor.RED+"Uh oh. You accidentally pulled up some hostile mobs!";
                    player.sendMessage(message);
                }, 1);
            }
        }
    }

    @EventHandler
    public void onReel(PlayerFishEvent e) {
        if (e.getState() != PlayerFishEvent.State.CAUGHT_FISH && e.getState() != PlayerFishEvent.State.REEL_IN) return;
        if (!minigameMap.containsKey(e.getPlayer().getUniqueId())) return;
        e.setCancelled(true);
        minigameMap.get(e.getPlayer().getUniqueId()).onReel();
    }

    private void spawnNetherMobs(Location location, ItemType rodType, Vector velocity) {
        NetherMob mob = NetherMob.getNetherMob(rodType);
        int amount = RandomUtil.getRandom().nextInt(mob.getMinAmount(), mob.getMaxAmount()+1);

        World world = location.getWorld();
        List<LivingEntity> entities = new ArrayList<>();
        for (int i = 0; i < amount; i++) {
            LivingEntity entity = (LivingEntity) world.spawnEntity(location, mob.getType());
            entity.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 200, 0, true, true));
            entity.setVelocity(mob.isReelsUp() ? new Vector(0, 1f, 0) : velocity);
            entities.add(entity);
        }
    }

    private ItemStack getTreasure(ItemType fishingRod, World.Environment environment) {
        // Treasure Chest
        if (Math.random() < (environment == World.Environment.THE_END ? 0.1 : 0.2))
            return switch (environment) {
                case NETHER -> new TreasureBundle(fishingRod).getItem();
                case THE_END -> new TreasureBox(fishingRod).getItem();
                default -> new TreasureChest(fishingRod).getItem();
            };
        return switch (environment) {
            case NETHER -> new TreasurePot(fishingRod).getItem();
            case THE_END -> new TreasureVase(fishingRod).getItem();
            default -> new TreasureSand(fishingRod).getItem();
        };
    }

    private Fish.FishType getCatch(List<BiomeGroup> biomes, ItemType bait, Set<ItemType> tackle) {
        Fish.FishType[] possibleFish = Arrays.stream(Fish.FishType.values())
                .filter(f -> biomes.contains(f.getBiome())
                        && Arrays.stream(f.getSeason()).toList().contains(Season.getSeason())
                        && f.getTime().isValid(BetterSurvival.getInstance().getDefaultWorld().getTime()))
                .toArray(Fish.FishType[]::new);

        int totalWeight = 0;
        for (Fish.FishType type : possibleFish) {
            int amount = getWeight(tackle, type);
            totalWeight += amount;
        }

        int idx = 0;
        for (double r = Math.random() * totalWeight; idx < possibleFish.length - 1; ++idx) {
            int amount = getWeight(tackle, possibleFish[idx]);
            r -= amount;
            if (r <= 0.0) break;
        }
        return possibleFish[idx];
    }

    private static int getWeight(Set<ItemType> tackle, Fish.FishType type) {
        int amount = type.getWeight();
        if (amount <= 30 && tackle.contains(ItemType.GOLD_BOBBER)) amount = (int) (amount * 0.5f);
        if (tackle.contains(ItemType.VIBRANT_BOBBER)) {
            if (amount <= 5) {
                amount *= 5;
            } else if (amount <= 15)
                amount = 25;
        }
        return amount;
    }


    public static void applyGlow(Item item) {
        if (ItemDataUtil.getStringValue(item.getItemStack(), "fishType").equals("")) return;

        // Add rarity glow to the caught fish
        for (ChatColor color : fishColors) {
            if (!item.getItemStack().getItemMeta().getDisplayName().startsWith(color+"")) continue;
            Bukkit.getScoreboardManager().getMainScoreboard().getTeam(color.name()).addEntry(item.getUniqueId()+"");
            item.setGlowing(true);
            break;
        }
    }
}
