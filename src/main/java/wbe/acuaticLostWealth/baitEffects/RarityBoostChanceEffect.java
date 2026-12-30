package wbe.acuaticLostWealth.baitEffects;

import org.bukkit.entity.FishHook;

public class RarityBoostChanceEffect extends BaitEffect {

    private String rarity;

    public RarityBoostChanceEffect(double value, String lore, String rarity) {
        super(value, lore);
        this.rarity = rarity;
    }

    public void activateEffect(FishHook hook) {
        utilities.addChanceToPlayer(hook, value, 3, rarity);
    }

    public String calculateLore() {
        return lore.replace("%value%", String.format("%.1f", value * 100));
    }
}
