package wbe.acuaticLostWealth.listeners;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import wbe.acuaticLostWealth.AcuaticLostWealth;

public class InventoryPickupItemListeners implements Listener {

    public InventoryPickupItemListeners() {
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void removeBait(InventoryPickupItemEvent event) {
        if(event.isCancelled()) {
            return;
        }

        NamespacedKey playerKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "player");
        Item item = event.getItem();
        if(item.getPersistentDataContainer().has(playerKey)) {
            event.setCancelled(true);
            return;
        }
    }
}
