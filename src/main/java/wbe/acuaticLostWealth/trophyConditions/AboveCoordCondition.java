package wbe.acuaticLostWealth.trophyConditions;

import org.bukkit.entity.Player;

public class AboveCoordCondition implements TrophyCondition {

    private double coordY;

    public AboveCoordCondition(double coordY) {
        this.coordY = coordY;
    }

    public boolean areConditionsMet(Player player) {
        return player.getLocation().getY() >= coordY;
    }
}
