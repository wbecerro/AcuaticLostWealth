package wbe.acuaticLostWealth.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import wbe.acuaticLostWealth.AcuaticLostWealth;
import wbe.acuaticLostWealth.config.PlayerTrophy;
import wbe.acuaticLostWealth.config.TrophyRarity;

import java.util.List;

public class PlayerJoinListeners implements Listener {

    @EventHandler(priority = EventPriority.NORMAL)
    public void handleTalismanEffectsOnJoin(PlayerJoinEvent event) {
        AcuaticLostWealth.utilities.loadPlayerData(event.getPlayer());
        List<PlayerTrophy> playerTrophies = AcuaticLostWealth.playerTrophies.get(event.getPlayer());
        if(playerTrophies == null || playerTrophies.isEmpty()) {
            return;
        }

        for(PlayerTrophy playerTrophy : playerTrophies) {
            for(TrophyRarity rarity : playerTrophy.getUnlockedTrophies().keySet()) {
                if(playerTrophy.getUnlockedTrophies().get(rarity)) {
                    playerTrophy.getTrophy().getEffects().get(rarity).activateEffect(event.getPlayer());
                }
            }
        }
    }
}
