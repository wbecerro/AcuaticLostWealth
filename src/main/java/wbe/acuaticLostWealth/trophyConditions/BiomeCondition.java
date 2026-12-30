package wbe.acuaticLostWealth.trophyConditions;

import org.bukkit.block.Biome;
import org.bukkit.entity.Player;

public class BiomeCondition implements TrophyCondition {

    private Biome biome;

    public BiomeCondition(Biome biome) {
        this.biome = biome;
    }

    public boolean areConditionsMet(Player player) {
        return player.getLocation().getBlock().getBiome().equals(biome);
    }
}
