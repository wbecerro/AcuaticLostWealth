package wbe.acuaticLostWealth.trophyConditions;

import org.bukkit.entity.Player;

public class UnderwaterCondition implements TrophyCondition {

    public UnderwaterCondition() {

    }

    public boolean areConditionsMet(Player player) {
        return player.isUnderWater();
    }
}
