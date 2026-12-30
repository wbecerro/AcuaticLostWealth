package wbe.acuaticLostWealth.config;

import org.bukkit.Material;
import wbe.acuaticLostWealth.trophyConditions.TrophyCondition;
import wbe.acuaticLostWealth.trophyEffects.TrophyEffect;

import java.util.List;
import java.util.Map;

public class Trophy {

    private String id;

    private double chance;

    private Material material;

    private String name;

    private List<String> lore;

    private boolean glow;

    private Map<TrophyRarity, TrophyEffect> effects;

    private TrophyCondition condition;

    public static String lockedIcon;

    public static String unlockedIcon;

    public Trophy(String id, double chance, Material material, String name, List<String> lore, boolean glow, Map<TrophyRarity, TrophyEffect> effects, TrophyCondition condition) {
        this.id = id;
        this.chance = chance;
        this.material = material;
        this.name = name;
        this.lore = lore;
        this.glow = glow;
        this.effects = effects;
        this.condition = condition;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public double getChance() {
        return chance;
    }

    public void setChance(double chance) {
        this.chance = chance;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getLore() {
        return lore;
    }

    public void setLore(List<String> lore) {
        this.lore = lore;
    }

    public boolean isGlow() {
        return glow;
    }

    public void setGlow(boolean glow) {
        this.glow = glow;
    }

    public Map<TrophyRarity, TrophyEffect> getEffects() {
        return effects;
    }

    public void setEffects(Map<TrophyRarity, TrophyEffect> effects) {
        this.effects = effects;
    }

    public TrophyCondition getCondition() {
        return condition;
    }

    public void setCondition(TrophyCondition condition) {
        this.condition = condition;
    }
}
