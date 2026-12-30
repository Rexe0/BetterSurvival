package me.rexe0.bettersurvival.weather;

import org.bukkit.ChatColor;

import java.awt.*;

public enum Time {
    ANY(ChatColor.GREEN+"Any"),
    DAWN(net.md_5.bungee.api.ChatColor.of(new Color(255, 197, 38))+"Dawn"),
    DAY(net.md_5.bungee.api.ChatColor.of(new Color(255, 242, 0))+"Day"),
    DUSK(net.md_5.bungee.api.ChatColor.of(new Color(235, 102, 0))+"Dusk"),
    NIGHT(net.md_5.bungee.api.ChatColor.of(new Color(0, 46, 196))+"Night"),

    LAVA_RAIN(ChatColor.GOLD+"Lava Rain"),
    VOID_RAIN(ChatColor.LIGHT_PURPLE+"Void Rain"),

    WINTER_SOLSTICE_NIGHT(Holiday.WINTER_SOLSTICE.getColor()+"Winter Solstice Night"),
    SALMON_RUN(Holiday.SALMON_RUN.getColor()+"Salmon Run");

    private String name;

    Time(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public boolean isValid(long ticks) {
        SeasonListener.Weather weather = SeasonListener.getCurrentWeather();
        return switch (this) {
            case ANY -> true;
            case DAWN -> ticks >= 23000 || ticks < 2000;
            case DAY -> ticks >= 2000 && ticks < 12000;
            case DUSK -> ticks >= 11000 && ticks < 14000;
            case NIGHT -> ticks >= 14000 && ticks < 23000;
            case WINTER_SOLSTICE_NIGHT -> Holiday.WINTER_SOLSTICE.isDay(SeasonListener.getDays()) && ticks >= 13000;
            case SALMON_RUN -> Holiday.SALMON_RUN.isDay(SeasonListener.getDays());
            case LAVA_RAIN,VOID_RAIN -> weather == SeasonListener.Weather.RAIN || weather == SeasonListener.Weather.STORM || weather == SeasonListener.Weather.TEMPEST
                    || weather == SeasonListener.Weather.SNOW || weather == SeasonListener.Weather.BLIZZARD;
        };
    }
}
