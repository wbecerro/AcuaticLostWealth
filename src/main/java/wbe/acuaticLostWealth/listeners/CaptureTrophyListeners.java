package wbe.acuaticLostWealth.listeners;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import wbe.acuaticLostWealth.AcuaticLostWealth;
import wbe.acuaticLostWealth.config.PlayerTrophy;
import wbe.acuaticLostWealth.events.CaptureTrophyEvent;

public class CaptureTrophyListeners implements Listener {

    public CaptureTrophyListeners() {
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void processTrophyCatch(CaptureTrophyEvent event) {
        if(event.isCancelled()) {
            return;
        }

        Player player = event.getPlayer();
        if(event.getRarity().getBroadcast() != null && !event.getRarity().getBroadcast().isBlank()) {
            Bukkit.getServer().broadcastMessage(event.getRarity().getBroadcast().replace("%player%", player.getName())
                    .replace("%trophy%", event.getTrophy().getName())
                    .replace("%rarity%", event.getRarity().getName()));
        }

        PlayerTrophy playerTrophy = AcuaticLostWealth.utilities.searchPlayerTrophy(player, event.getTrophy());
        playerTrophy.addCatch(event.getAmount());
    }
}
