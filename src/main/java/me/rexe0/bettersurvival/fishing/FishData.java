package me.rexe0.bettersurvival.fishing;

import me.rexe0.bettersurvival.item.fishing.Fish;

import java.util.Map;

public class FishData {
    private Map<Fish.FishType, Integer> map;
    private boolean hasCaughtRareFish;
    private boolean hasCaughtRareNetherFish;
    private boolean hasCaughtRareVoidFish;

    public FishData(Map<Fish.FishType, Integer> map, boolean hasCaughtRareFish, boolean hasCaughtRareNetherFish, boolean hasCaughtRareVoidFish) {
        this.map = map;
        this.hasCaughtRareFish = hasCaughtRareFish;
        this.hasCaughtRareNetherFish = hasCaughtRareNetherFish;
        this.hasCaughtRareVoidFish = hasCaughtRareVoidFish;
    }

    public boolean hasCaughtRareFish() {
        return hasCaughtRareFish;
    }

    public void setHasCaughtRareFish(boolean hasCaughtRareFish) {
        this.hasCaughtRareFish = hasCaughtRareFish;
    }

    public boolean hasCaughtRareNetherFish() {
        return hasCaughtRareNetherFish;
    }

    public void setHasCaughtRareNetherFish(boolean hasCaughtRareNetherFish) {
        this.hasCaughtRareNetherFish = hasCaughtRareNetherFish;
    }

    public boolean hasCaughtRareVoidFish() {
        return hasCaughtRareVoidFish;
    }

    public void setHasCaughtRareVoidFish(boolean hasCaughtRareVoidFish) {
        this.hasCaughtRareVoidFish = hasCaughtRareVoidFish;
    }

    public void addFish(Fish.FishType type) {
        map.putIfAbsent(type, 0);
        map.put(type, map.get(type)+1);
    }

    public int getAmountFished(Fish.FishType type) {
        map.putIfAbsent(type, 0);
        return map.get(type);
    }
    public Map<Fish.FishType, Integer> getFishes() {
        return map;
    }
}
