package wbe.acuaticLostWealth.baitEffects;

import org.bukkit.entity.FishHook;

public class ItemChanceEffect extends BaitEffect {

    public ItemChanceEffect(double value, String lore) {
        super(value, lore);
    }

    public void activateEffect(FishHook hook) {
        utilities.addChanceToPlayer(hook, value, 0, "");
    }
}
