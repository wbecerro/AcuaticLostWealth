package wbe.acuaticLostWealth.baitEffects;

import org.bukkit.entity.FishHook;

public class TrophyChanceEffect extends BaitEffect {

    public TrophyChanceEffect(double value, String lore) {
        super(value, lore);
    }

    public void activateEffect(FishHook hook) {
        utilities.addChanceToPlayer(hook, value, 4, "");
    }
}
