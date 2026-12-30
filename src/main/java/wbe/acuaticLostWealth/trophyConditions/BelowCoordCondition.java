package wbe.acuaticLostWealth.trophyConditions;

import org.bukkit.entity.Player;

public class BelowCoordCondition implements TrophyCondition {

    private double coordY;

    public BelowCoordCondition(double coordY) {
        this.coordY = coordY;
    }

    public boolean areConditionsMet(Player player) {
        return player.getLocation().getY() <= coordY;
    }
}
