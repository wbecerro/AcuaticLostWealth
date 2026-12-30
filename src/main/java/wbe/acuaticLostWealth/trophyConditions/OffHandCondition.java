package wbe.acuaticLostWealth.trophyConditions;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class OffHandCondition implements TrophyCondition {

    public OffHandCondition() {

    }

    public boolean areConditionsMet(Player player) {
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        if(mainHand.getType().equals(Material.FISHING_ROD)) {
            return false;
        }

        ItemStack offHand = player.getInventory().getItemInOffHand();
        return offHand.getType().equals(Material.FISHING_ROD);
    }
}
