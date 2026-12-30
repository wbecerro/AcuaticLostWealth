package wbe.acuaticLostWealth.papi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import wbe.acuaticLostWealth.AcuaticLostWealth;
import wbe.acuaticLostWealth.config.PlayerTrophy;
import wbe.acuaticLostWealth.config.Trophy;
import wbe.acuaticLostWealth.config.TrophyRarity;
import wbe.acuaticLostWealth.rarities.FishingRarity;
import wbe.acuaticLostWealth.util.Utilities;

public class PapiExtension extends PlaceholderExpansion {

    private Utilities utilities;

    public PapiExtension() {
        this.utilities = new Utilities();
    }

    @Override
    public String getIdentifier() {
        return "AcuaticLostWealth";
    }

    @Override
    public String getAuthor() {
        return "wbe";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if(params.equalsIgnoreCase("itemchance")) {
            return String.format("%.2f", utilities.getPlayerItemChance(player.getPlayer(), null));
        } else if(params.equalsIgnoreCase("creaturechance")) {
            return String.format("%.2f", utilities.getPlayerCreatureChance(player.getPlayer(), null));
        } else if(params.equalsIgnoreCase("doublechance")) {
            return String.format("%.2f", utilities.getPlayerDoubleChance(player.getPlayer(), null));
        } else if(params.equalsIgnoreCase("trophychance")) {
            return String.format("%.2f", utilities.getPlayerTrophyChance(player.getPlayer(), null));
        } else if(params.contains("chance")) {
            String rarityName = params.replace("chance", "");
            return utilities.showRarityChance(rarityName, player.getPlayer(), null);
        } else if(params.contains("trophy")) {
            String[] parameters = params.split("_");
            TrophyRarity rarity = AcuaticLostWealth.config.trophyRarities.get(parameters[0]);
            Trophy trophy = utilities.searchTrophy(parameters[1]);
            PlayerTrophy playerTrophy = utilities.searchPlayerTrophy(player.getPlayer(), trophy);
            if(rarity.isHideLocked() && !playerTrophy.getUnlockedTrophies().get(rarity)) {
                return "";
            }

            String icon = playerTrophy.getUnlockedTrophies().get(rarity) ? Trophy.unlockedIcon : Trophy.lockedIcon;
            return rarity.getColor() + icon;
        } else if(params.contains("catches")) {
            String[] parameters = params.split("_");
            Trophy trophy = utilities.searchTrophy(parameters[0]);
            PlayerTrophy playerTrophy = utilities.searchPlayerTrophy(player.getPlayer(), trophy);
            return String.valueOf(playerTrophy.getCatches());
        }

        return null;
    }
}
