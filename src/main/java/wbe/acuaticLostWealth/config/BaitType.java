package wbe.acuaticLostWealth.config;

import org.bukkit.Material;
import org.bukkit.entity.FishHook;
import wbe.acuaticLostWealth.baitEffects.BaitEffect;

import java.util.List;
import java.util.Set;

public class BaitType {

    private String id;

    private Material material;

    private String name;

    private List<String> lore;

    private boolean glow;

    private Set<BaitEffect> effects;

    public BaitType(String id, Material material, String name, List<String> lore, boolean glow, Set<BaitEffect> effects) {
        this.id = id;
        this.material = material;
        this.name = name;
        this.lore = lore;
        this.glow = glow;
        this.effects = effects;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public Set<BaitEffect> getEffects() {
        return effects;
    }

    public void setEffects(Set<BaitEffect> effects) {
        this.effects = effects;
    }

    public void activateBaitEffects(FishHook hook) {
        for(BaitEffect effect : effects) {
            effect.activateEffect(hook);
        }
    }
}
