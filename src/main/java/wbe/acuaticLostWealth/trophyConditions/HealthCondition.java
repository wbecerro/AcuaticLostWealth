package wbe.acuaticLostWealth.trophyConditions;

import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

public class HealthCondition implements TrophyCondition {

    private double percent;

    public HealthCondition(double percent) {
        this.percent = percent;
    }

    public boolean areConditionsMet(Player player) {
        return player.getAttribute(Attribute.MAX_HEALTH).getValue() * percent >= player.getHealth();
    }
}
