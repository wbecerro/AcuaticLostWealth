package wbe.acuaticLostWealth.baitEffects;

import org.bukkit.entity.FishHook;
import wbe.acuaticLostWealth.util.Utilities;

public abstract class BaitEffect {

    protected double value;

    protected String lore;

    protected final Utilities utilities = new Utilities();

    public BaitEffect(double value, String lore) {
        this.value = value;
        this.lore = lore;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public String getLore() {
        return lore;
    }

    public void setLore(String lore) {
        this.lore = lore;
    }

    public abstract void activateEffect(FishHook hook);

    public String calculateLore() {
        return lore.replace("%value%", String.format("%.1f", value));
    }
}
