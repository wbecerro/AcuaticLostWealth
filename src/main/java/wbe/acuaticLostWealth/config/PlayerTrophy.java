package wbe.acuaticLostWealth.config;

import org.bukkit.entity.Player;

import java.util.Map;

public class PlayerTrophy {

    private Trophy trophy;

    private Map<TrophyRarity, Boolean> unlockedTrophies;

    private int catches;

    public PlayerTrophy(Trophy trophy, Map<TrophyRarity, Boolean> unlockedTrophies, int catches) {
        this.trophy = trophy;
        this.unlockedTrophies = unlockedTrophies;
        this.catches = catches;
    }

    public Trophy getTrophy() {
        return trophy;
    }

    public void setTrophy(Trophy trophy) {
        this.trophy = trophy;
    }

    public Map<TrophyRarity, Boolean> getUnlockedTrophies() {
        return unlockedTrophies;
    }

    public void setUnlockedTrophies(Map<TrophyRarity, Boolean> unlockedTrophies) {
        this.unlockedTrophies = unlockedTrophies;
    }

    public int getCatches() {
        return catches;
    }

    public void setCatches(int catches) {
        this.catches = catches;
    }

    public void addCatch(int amount) {
        catches += amount;
    }

    public boolean unlockTrophy(TrophyRarity rarity, Player player) {
        if(unlockedTrophies.get(rarity)) {
            return false;
        }

        unlockedTrophies.put(rarity, true);
        trophy.getEffects().get(rarity).activateEffect(player);
        return true;
    }

    public void lockTrophy(TrophyRarity rarity, Player player) {
        unlockedTrophies.put(rarity, false);
        trophy.getEffects().get(rarity).deactivateEffect(player);
    }
}
