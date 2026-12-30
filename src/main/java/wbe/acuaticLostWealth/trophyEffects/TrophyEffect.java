package wbe.acuaticLostWealth.trophyEffects;

import org.bukkit.entity.Player;

public abstract class TrophyEffect {

    protected double value;

    public TrophyEffect(double value) {
        this.value = value;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public abstract void activateEffect(Player player);

    public abstract void deactivateEffect(Player player);
}
