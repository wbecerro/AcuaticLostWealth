package wbe.acuaticLostWealth.trophyConditions;

import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

public class AttributeCondition implements TrophyCondition {

    private Attribute attribute;

    private double value;

    public AttributeCondition(Attribute attribute, double value) {
        this.attribute = attribute;
        this.value = value;
    }

    public boolean areConditionsMet(Player player) {
        return player.getAttribute(attribute).getValue() >= value;
    }
}
