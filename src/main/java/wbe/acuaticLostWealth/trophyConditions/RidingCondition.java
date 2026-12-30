package wbe.acuaticLostWealth.trophyConditions;

import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public class RidingCondition implements TrophyCondition {

    private EntityType type;

    public RidingCondition(EntityType type) {
        this.type = type;
    }

    public boolean areConditionsMet(Player player) {
        if(!player.isInsideVehicle()) {
            return false;
        }

        return player.getVehicle().getType().equals(type);
    }
}
