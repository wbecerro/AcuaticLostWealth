package wbe.acuaticLostWealth.listeners;

import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import wbe.acuaticLostWealth.events.RemoveBaitEvent;
import wbe.acuaticLostWealth.util.Utilities;

public class RemoveBaitListeners implements Listener {

    private Utilities utilities;

    public RemoveBaitListeners() {
        this.utilities = new Utilities();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void removeBait(RemoveBaitEvent event) {
        if(event.isCancelled()) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack bait = utilities.searchBait(player);
        if(bait != null) {
            ItemStack removable = new ItemStack(bait);
            removable.setAmount(1);
            player.getInventory().removeItem(new ItemStack[]{new ItemStack(removable)});
        }
    }
}
