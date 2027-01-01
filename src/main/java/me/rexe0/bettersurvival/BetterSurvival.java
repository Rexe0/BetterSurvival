package me.rexe0.bettersurvival;

import com.jeff_media.customblockdata.CustomBlockData;
import me.rexe0.bettersurvival.basketball.BasketballEntity;
import me.rexe0.bettersurvival.basketball.BasketballListener;
import me.rexe0.bettersurvival.config.ConfigLoader;
import me.rexe0.bettersurvival.enchanting.AnvilChanges;
import me.rexe0.bettersurvival.enchanting.EnchantmentTableChanges;
import me.rexe0.bettersurvival.farming.*;
import me.rexe0.bettersurvival.farming.alcohol.AgingListener;
import me.rexe0.bettersurvival.farming.alcohol.AlcoholListener;
import me.rexe0.bettersurvival.farming.alcohol.DistillListener;
import me.rexe0.bettersurvival.farming.alcohol.FermentListener;
import me.rexe0.bettersurvival.farming.alcohol.customers.CustomerListener;
import me.rexe0.bettersurvival.fishing.*;
import me.rexe0.bettersurvival.fletchingtable.FletchingTableGUI;
import me.rexe0.bettersurvival.gear.AnvilRepair;
import me.rexe0.bettersurvival.gear.PathChanges;
import me.rexe0.bettersurvival.golf.GolfBallEntity;
import me.rexe0.bettersurvival.golf.GolfClubLogic;
import me.rexe0.bettersurvival.item.ItemListener;
import me.rexe0.bettersurvival.item.ItemType;
import me.rexe0.bettersurvival.item.golf.GolfTee;
import me.rexe0.bettersurvival.minecarts.ChainedMinecart;
import me.rexe0.bettersurvival.minecarts.MinecartChanges;
import me.rexe0.bettersurvival.minecarts.RailRecipes;
import me.rexe0.bettersurvival.mining.DeepDarkChanges;
import me.rexe0.bettersurvival.mining.MiningListener;
import me.rexe0.bettersurvival.mobs.*;
import me.rexe0.bettersurvival.smithing.PouringListener;
import me.rexe0.bettersurvival.smithing.SmeltingListener;
import me.rexe0.bettersurvival.util.ItemDataUtil;
import me.rexe0.bettersurvival.weather.HolidayListener;
import me.rexe0.bettersurvival.weather.LightningRodChanges;
import me.rexe0.bettersurvival.weather.SeasonListener;
import me.rexe0.bettersurvival.worldgen.DeepOceanGenerator;
import me.rexe0.bettersurvival.worldgen.WorldGeneration;
import me.rexe0.bettersurvival.worldgen.structures.StructureOrderManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.inventory.Recipe;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public final class BetterSurvival extends JavaPlugin {
    private static BetterSurvival instance;
    private static final String defaultWorld = "world";

    private static ConfigLoader configLoader;

    private Map<NamespacedKey, Recipe> recipes;
    private BukkitRunnable structureOrderManagerRunnable;
    private ChummedWaterManager chummedWaterManager;

    public static ConfigLoader getConfigLoader() {
        return configLoader;
    }

    public ChummedWaterManager getChummedWaterManager() {
        return chummedWaterManager;
    }

    public World getDefaultWorld() {
        return Bukkit.getWorld(defaultWorld);
    }
    public World getDefaultNether() {
        return Bukkit.getWorld(defaultWorld+"_nether");
    }
    public World getDefaultEnd() {
        return Bukkit.getWorld(defaultWorld+"_the_end");
    }

    public static BetterSurvival getInstance() {
        return instance;
    }

    public Map<NamespacedKey, Recipe> getRecipes() {
        return recipes;
    }

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        ConfigLoader loader = new ConfigLoader(getConfig());
        getCommand("bettersurvivalreload").setExecutor(loader);
        configLoader = loader;

        chummedWaterManager = new ChummedWaterManager(this);

        generateStructuresFiles();

        FishFile.fileCheck();
        FishFile.loadData();

        CustomDragon.register(this);
        getServer().getPluginManager().registerEvents(new WorldGeneration(), this);
        getServer().getPluginManager().registerEvents(new AnvilRepair(), this);
        getServer().getPluginManager().registerEvents(new ElderGuardianDrops(), this);
        getServer().getPluginManager().registerEvents(new GrowthModifier(), this);
        getServer().getPluginManager().registerEvents(new HarvestModifier(), this);
        getServer().getPluginManager().registerEvents(new AnimalBreeding(), this);
        getServer().getPluginManager().registerEvents(new ComposterChanges(), this);
        getServer().getPluginManager().registerEvents(new FoodModifications(), this);
        getServer().getPluginManager().registerEvents(new PhantomChange(), this);
        getServer().getPluginManager().registerEvents(new PiglinChange(), this);
        getServer().getPluginManager().registerEvents(new VillagerChange(), this);
        getServer().getPluginManager().registerEvents(new FletchingTableGUI(), this);
        getServer().getPluginManager().registerEvents(new WanderingTrader(), this);
        getServer().getPluginManager().registerEvents(new SolsticeGlowSquid(), this);
        getServer().getPluginManager().registerEvents(new ChainedMinecart(), this);
        getServer().getPluginManager().registerEvents(new MinecartChanges(), this);
        getServer().getPluginManager().registerEvents(new HorseBreeding(), this);
        getServer().getPluginManager().registerEvents(new LightningRodChanges(), this);
        getServer().getPluginManager().registerEvents(new EnderDragonChanges(), this);
        getServer().getPluginManager().registerEvents(new CatchListener(), this);
        getServer().getPluginManager().registerEvents(new ItemListener(), this);
        getServer().getPluginManager().registerEvents(new CannabisListener(), this);
        getServer().getPluginManager().registerEvents(new CocaineListener(), this);
        getServer().getPluginManager().registerEvents(new DeepDarkChanges(), this);
        getServer().getPluginManager().registerEvents(new CriticalAttackListener(), this);
        getServer().getPluginManager().registerEvents(new DistillListener(), this);
        getServer().getPluginManager().registerEvents(new FermentListener(), this);
        getServer().getPluginManager().registerEvents(new AgingListener(), this);
        getServer().getPluginManager().registerEvents(new AlcoholListener(), this);
        getServer().getPluginManager().registerEvents(new CustomerListener(), this);
        getServer().getPluginManager().registerEvents(new MiningListener(), this);
        getServer().getPluginManager().registerEvents(new WolfChange(), this);
        getServer().getPluginManager().registerEvents(GolfClubLogic.getInstance(), this);
        getServer().getPluginManager().registerEvents(new PearlListener(), this);
        getServer().getPluginManager().registerEvents(WitherChanges.getInstance(), this);
        getServer().getPluginManager().registerEvents(new SmeltingListener(), this);
        getServer().getPluginManager().registerEvents(new PouringListener(), this);
        getServer().getPluginManager().registerEvents(new SnifferChanges(), this);
        getServer().getPluginManager().registerEvents(new EnchantmentTableChanges(), this);
        getServer().getPluginManager().registerEvents(new LibrarianChanges(), this);
        getServer().getPluginManager().registerEvents(new NetheriteRodListener(), this);
        getServer().getPluginManager().registerEvents(new JewelListener(), this);
        getServer().getPluginManager().registerEvents(new AnvilChanges(), this);
        getServer().getPluginManager().registerEvents(new HappyGhastChanges(), this);
        getServer().getPluginManager().registerEvents(new DiamondListener(), this);
        getServer().getPluginManager().registerEvents(new PathChanges(), this);
        getServer().getPluginManager().registerEvents(BasketballListener.getInstance(), this);

        CustomBlockData.registerListener(this);

        recipes = new HashMap<>();
        recipes.put(RailRecipes.getRailRecipe().getKey(), RailRecipes.getRailRecipe());
        recipes.put(FoodModifications.getSuspiciousStewRecipe().getKey(), FoodModifications.getSuspiciousStewRecipe());
        for (ItemType type : ItemType.values()) {
            recipes.putAll(type.getItem().getRecipes());

            Recipe recipe = type.getItem().getRecipe();
            if (recipe != null) recipes.put(new NamespacedKey(this, type.getItem().getID()), recipe);

        }
        Bukkit.getScheduler().runTask(this, () -> {
            Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
            for (ChatColor color : ChatColor.values()) {
                if (!color.isColor()) continue;
                if (board.getTeam(color.name()) == null)
                    board.registerNewTeam(color.name());

                Team team = board.getTeam(color.name());
                team.setColor(color);
            }
        });
        recipes.values().forEach(r -> getServer().addRecipe(r));

        WolfChange.startRunnable();

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            ChainedMinecart.run();
            SeasonListener.run();
            HolidayListener.run();
            CannabisListener.run();
            CocaineListener.run();
            DeepDarkChanges.run();
            AnimalBreeding.run();
            WanderingTrader.run();
            GolfTee.run();
            GolfClubLogic.getInstance().run();
            WitherChanges.getInstance().run();
            PathChanges.run();

            for (GolfBallEntity golfBall : GolfBallEntity.getGolfBalls().toArray(new GolfBallEntity[0]))
                golfBall.run();

            BasketballListener.getInstance().run();
        }, 0, 1);
        Bukkit.getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach((player) -> {
            for (ItemType type : ItemType.values()) {
                if (ItemDataUtil.isItem(player.getEquipment().getItemInMainHand(), type.getItem().getID())
                        || ItemDataUtil.isItem(player.getEquipment().getItemInOffHand(), type.getItem().getID()))
                    type.getItem().holdCheck(player);
                if (ItemDataUtil.isItem(player.getEquipment().getHelmet(), type.getItem().getID())
                        || ItemDataUtil.isItem(player.getEquipment().getChestplate(), type.getItem().getID())
                        || ItemDataUtil.isItem(player.getEquipment().getLeggings(), type.getItem().getID())
                        || ItemDataUtil.isItem(player.getEquipment().getBoots(), type.getItem().getID()))
                    type.getItem().armorEquipped(player);
            }
            JewelListener.helmetCheck(player);
        }), 0, 5);
        structureOrderManagerRunnable = StructureOrderManager.getInstance().start();

        Bukkit.getScheduler().runTaskTimer(this, CustomerListener::run, 0, 20);

        Bukkit.getScheduler().runTaskTimer(getInstance(), () -> Bukkit.getOnlinePlayers().forEach(AlcoholListener::alcoholTick), 0, 1200);
    }

    @Override
    public void onDisable() {
        // Clear all golf balls
        for (GolfBallEntity golfBall : GolfBallEntity.getGolfBalls().toArray(new GolfBallEntity[0]))
            golfBall.remove();
        for (BasketballEntity basketball : BasketballEntity.getBasketballs().toArray(new BasketballEntity[0]))
            basketball.remove();

        chummedWaterManager.shutdown();

        recipes.keySet().forEach(r -> getServer().removeRecipe(r));

        FishFile.saveData();
        structureOrderManagerRunnable.cancel();
        try
        {
            Thread.sleep(100);
        }
        catch (InterruptedException ignored)
        {
        }
    }

    @Override
    public ChunkGenerator getDefaultWorldGenerator(String worldName, String id) {
        return new DeepOceanGenerator();
    }

    public void generateStructuresFiles() {
        final String prefix = "structures/";
        int copied = 0;

        try (JarFile jar = new JarFile(getFile())) {
            final Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                final JarEntry entry = entries.nextElement();
                final String name = entry.getName();
                if (entry.isDirectory() || !name.startsWith(prefix)) continue;

                saveResource(name, true);
                copied++;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        getLogger().info("Copied " + copied + " structure files");
    }
}
