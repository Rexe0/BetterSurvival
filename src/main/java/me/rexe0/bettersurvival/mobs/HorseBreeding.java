package me.rexe0.bettersurvival.mobs;

import me.rexe0.bettersurvival.util.RandomUtil;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Horse;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityBreedEvent;

public class HorseBreeding implements Listener {
    private final double MAX_VARIATION = 0.1;

    private final double HEALTH_MIN = 20;
    private final double HEALTH_MAX = 40;

    private final double SPEED_MIN = 0.15;
    private final double SPEED_MAX = 0.5;

    private final double JUMP_MIN = 0.4;
    private final double JUMP_MAX = 1.2;

    private final double STAT_BUDGET = 2.25;

    private record Stat(Attribute attribute, double min, double max) {}

    private final Stat[] STATS = {
            new Stat(Attribute.MAX_HEALTH, HEALTH_MIN, HEALTH_MAX),
            new Stat(Attribute.MOVEMENT_SPEED, SPEED_MIN, SPEED_MAX),
            new Stat(Attribute.JUMP_STRENGTH, JUMP_MIN, JUMP_MAX)
    };

    @EventHandler
    public void onSpawn(CreatureSpawnEvent e) {
        if (e.getSpawnReason() == CreatureSpawnEvent.SpawnReason.BREEDING) return;
        if (!(e.getEntity() instanceof Horse horse)) return;

        for (Stat stat : STATS) {
            double value = RandomUtil.getRandom().nextDouble(stat.min(), stat.max() * 0.75);
            horse.getAttribute(stat.attribute()).setBaseValue(value);
        }
        horse.setHealth(horse.getAttribute(Attribute.MAX_HEALTH).getValue());
    }

    @EventHandler
    public void onBreed(EntityBreedEvent e) {
        if (!(e.getFather() instanceof Horse father && e.getMother() instanceof Horse mother)) return;
        if (!(e.getEntity() instanceof Horse foal)) return;

        double[] scores = new double[STATS.length];
        double total = 0;
        int weakest = 0;

        for (int i = 0; i < STATS.length; i++) {
            Stat stat = STATS[i];
            double average = (father.getAttribute(stat.attribute()).getBaseValue()
                    + mother.getAttribute(stat.attribute()).getBaseValue()) / 2;
            double variation = RandomUtil.getRandom().nextDouble(-MAX_VARIATION, MAX_VARIATION);
            double score = (average - stat.min()) / (stat.max() - stat.min()) + variation;

            scores[i] = Math.max(0, Math.min(1, score));
            total += scores[i];
            if (scores[i] < scores[weakest]) weakest = i;
        }

        if (total > STAT_BUDGET) scores[weakest] -= total - STAT_BUDGET;

        for (int i = 0; i < STATS.length; i++) {
            Stat stat = STATS[i];
            double value = stat.min() + scores[i] * (stat.max() - stat.min());
            foal.getAttribute(stat.attribute()).setBaseValue(value);
        }
        foal.setHealth(foal.getAttribute(Attribute.MAX_HEALTH).getValue());
    }
}