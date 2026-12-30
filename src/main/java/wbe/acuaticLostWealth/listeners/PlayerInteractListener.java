package wbe.acuaticLostWealth.listeners;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import wbe.acuaticLostWealth.AcuaticLostWealth;
import wbe.acuaticLostWealth.config.PlayerTrophy;
import wbe.acuaticLostWealth.config.Trophy;
import wbe.acuaticLostWealth.config.TrophyRarity;
import wbe.acuaticLostWealth.events.CaptureTrophyEvent;
import wbe.acuaticLostWealth.events.UnlockTrophyEvent;

public class PlayerInteractListener implements Listener {

    @EventHandler(priority = EventPriority.NORMAL)
    public void playerInteractPetEgg(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if(event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        ItemStack item = event.getItem();
        if(item == null || item.getType().equals(Material.AIR)) {
            return;
        }

        ItemMeta meta = item.getItemMeta();
        if(meta == null) {
            return;
        }

        NamespacedKey trophyKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "trophy");
        NamespacedKey rarityKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "rarity");
        if(!meta.getPersistentDataContainer().has(trophyKey)) {
            return;
        }

        if(!meta.getPersistentDataContainer().has(rarityKey)) {
            return;
        }

        Trophy trophy = AcuaticLostWealth.utilities.searchTrophy(meta.getPersistentDataContainer().get(trophyKey, PersistentDataType.STRING));
        if(trophy == null) {
            event.setCancelled(true);
            return;
        }

        TrophyRarity rarity = AcuaticLostWealth.config.trophyRarities.get(meta.getPersistentDataContainer().get(rarityKey, PersistentDataType.STRING));
        if(rarity == null) {
            event.setCancelled(true);
            return;
        }

        PlayerTrophy playerTrophy = AcuaticLostWealth.utilities.searchPlayerTrophy(player, trophy);
        if(playerTrophy.getUnlockedTrophies().get(rarity)) {
            event.setCancelled(true);
            player.sendMessage(AcuaticLostWealth.messages.alreadyUnlockedTrophy.replace("%trophy%", trophy.getName())
                    .replace("%rarity%", rarity.getName()));
            return;
        }

        playerTrophy.getUnlockedTrophies().put(rarity, true);
        playerTrophy.getTrophy().getEffects().get(rarity).activateEffect(player);
        player.sendMessage(AcuaticLostWealth.messages.trophyUnlocked.replace("%trophy%", trophy.getName())
                .replace("%rarity%", rarity.getName()));
        AcuaticLostWealth.getInstance().getServer().getPluginManager().callEvent(new UnlockTrophyEvent(player, trophy, rarity));
        event.getItem().setAmount(event.getItem().getAmount() - 1);
        event.setCancelled(true);
    }
}
