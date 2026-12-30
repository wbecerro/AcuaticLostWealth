package wbe.acuaticLostWealth.baitEffects;

import org.bukkit.entity.FishHook;

public class CreatureChanceEffect extends BaitEffect {

    public CreatureChanceEffect(double value, String lore) {
        super(value, lore);
    }

    public void activateEffect(FishHook hook) {
        utilities.addChanceToPlayer(hook, value, 1, "");
    }
}
