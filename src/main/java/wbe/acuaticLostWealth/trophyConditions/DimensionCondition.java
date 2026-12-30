package wbe.acuaticLostWealth.trophyConditions;

import org.bukkit.World;
import org.bukkit.entity.Player;

public class DimensionCondition implements TrophyCondition {

    private World.Environment environment;

    public DimensionCondition(World.Environment environment) {
        this.environment = environment;
    }

    public boolean areConditionsMet(Player player) {
        return player.getWorld().getEnvironment().equals(environment);
    }
}
