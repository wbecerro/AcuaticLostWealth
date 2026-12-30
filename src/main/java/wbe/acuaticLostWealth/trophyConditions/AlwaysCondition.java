package wbe.acuaticLostWealth.trophyConditions;

import org.bukkit.entity.Player;

public class AlwaysCondition implements TrophyCondition {

    public AlwaysCondition() {

    }

    public boolean areConditionsMet(Player player) {
        return true;
    }
}
