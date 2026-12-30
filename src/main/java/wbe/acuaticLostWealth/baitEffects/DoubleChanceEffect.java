package wbe.acuaticLostWealth.baitEffects;

import org.bukkit.entity.FishHook;

public class DoubleChanceEffect extends BaitEffect {

    public DoubleChanceEffect(double value, String lore) {
        super(value, lore);
    }

    public void activateEffect(FishHook hook) {
        utilities.addChanceToPlayer(hook, value, 2, "");
    }
}
