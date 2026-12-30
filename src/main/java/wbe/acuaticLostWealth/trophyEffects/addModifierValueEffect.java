package wbe.acuaticLostWealth.trophyEffects;

import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlotGroup;
import wbe.acuaticLostWealth.AcuaticLostWealth;
import wbe.acuaticLostWealth.util.Utilities;

public class addModifierValueEffect extends TrophyEffect {

    private Attribute attribute;

    private NamespacedKey attributeKey;

    private Utilities utilities = new Utilities();

    public addModifierValueEffect(double value, Attribute attribute, String trophyId, String rarityId) {
        super(value);
        this.attribute = attribute;
        attributeKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "trophy" + attribute.getKey().getKey() + trophyId + rarityId);
    }

    public void activateEffect(Player player) {
        AttributeModifier attributeModifier = new AttributeModifier(attributeKey, value,
                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.ANY);

        AttributeModifier oldAttribute = utilities.searchModifier(player.getAttribute(attribute).getModifiers(), attributeKey);
        if(oldAttribute != null) {
            return;
        }

        player.getAttribute(attribute).addModifier(attributeModifier);
    }

    public void deactivateEffect(Player player) {
        AttributeModifier attributeModifier = utilities.searchModifier(player.getAttribute(attribute).getModifiers(), attributeKey);
        if(attributeModifier == null) {
            return;
        }

        player.getAttribute(attribute).removeModifier(attributeModifier);
    }
}
