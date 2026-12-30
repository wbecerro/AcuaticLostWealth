package wbe.acuaticLostWealth.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import wbe.acuaticLostWealth.AcuaticLostWealth;
import wbe.acuaticLostWealth.config.PlayerTrophy;
import wbe.acuaticLostWealth.config.TrophyRarity;

import java.util.List;

public class PlayerQuitListeners implements Listener {

    @EventHandler(priority = EventPriority.NORMAL)
    public void handleTalismanEffectsOnJoin(PlayerQuitEvent event) {
        AcuaticLostWealth.utilities.savePlayerData(event.getPlayer());
        List<PlayerTrophy> playerTrophies = AcuaticLostWealth.playerTrophies.get(event.getPlayer());
        if(playerTrophies == null || playerTrophies.isEmpty()) {
            return;
        }

        for(PlayerTrophy playerTrophy : playerTrophies) {
            for(TrophyRarity rarity : playerTrophy.getUnlockedTrophies().keySet()) {
                if(playerTrophy.getUnlockedTrophies().get(rarity)) {
                    playerTrophy.getTrophy().getEffects().get(rarity).deactivateEffect(event.getPlayer());
                }
            }
        }

        AcuaticLostWealth.playerTrophies.remove(event.getPlayer());
    }
}
