package wbe.acuaticLostWealth.trophyConditions;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

public class PotionEffectCondition implements TrophyCondition {

    private PotionEffectType type;

    public PotionEffectCondition(PotionEffectType type) {
        this.type = type;
    }

    public boolean areConditionsMet(Player player) {
        return player.hasPotionEffect(type);
    }
}
