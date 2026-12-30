package wbe.acuaticLostWealth.config;

import com.gmail.nossr50.datatypes.skills.PrimarySkillType;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Biome;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import wbe.acuaticLostWealth.baitEffects.*;
import wbe.acuaticLostWealth.rarities.FishingRarity;
import wbe.acuaticLostWealth.rarities.Reward;
import wbe.acuaticLostWealth.rarities.RewardCommand;
import wbe.acuaticLostWealth.rarities.RewardItem;
import wbe.acuaticLostWealth.trophyConditions.*;
import wbe.acuaticLostWealth.trophyEffects.TrophyEffect;
import wbe.acuaticLostWealth.trophyEffects.addModifierScaleEffect;
import wbe.acuaticLostWealth.trophyEffects.addModifierValueEffect;
import wbe.hephaestusForge.HephaestusForge;

import java.util.*;

public class Config {

    private FileConfiguration config;

    public double baseItemChance;
    public double baseCreatureChance;
    public double baseDoubleDropChance;
    public double baseTrophyChance;
    public String itemMode;
    public String creatureMode;

    public String doubleDropSound;
    public String changeModeSound;
    public String fishCaughtSound;
    public String trophyCaughtSound;

    public String rodName;
    public List<String> rodLore = new ArrayList<>();
    public String rodMode;
    public String rodItemChance;
    public String rodCreatureChance;
    public String rodDoubleChance;
    public String rodTrophyChance;
    public String boostChance;

    public List<FishingRarity> rarities = new ArrayList<>();
    public double totalRarityWeight = 0;

    public Map<String, BaitType> baits = new HashMap<>();

    public Map<String, TrophyRarity> trophyRarities = new HashMap<>();
    public List<TrophyRarity> trophyRaritiesList = new ArrayList<>();
    public List<Trophy> trophies = new ArrayList<>();

    public Config(FileConfiguration config) {
        this.config = config;

        baseItemChance = config.getDouble("Config.baseItemChance");
        baseCreatureChance = config.getDouble("Config.baseCreatureChance");
        baseDoubleDropChance = config.getDouble("Config.baseDoubleDropChance");
        baseTrophyChance = config.getDouble("Config.baseTrophyChance");
        itemMode = config.getString("Config.itemMode").replace("&", "§");
        creatureMode = config.getString("Config.creatureMode").replace("&", "§");
        doubleDropSound = config.getString("Sounds.doubleDropSound");
        changeModeSound = config.getString("Sounds.changeModeSound");
        fishCaughtSound = config.getString("Sounds.fishCaughtSound");
        trophyCaughtSound = config.getString("Sounds.trophyCaughtSound");
        rodName = config.getString("Items.FishingRod.name").replace("&", "§");
        rodLore = config.getStringList("Items.FishingRod.lore");
        rodMode = config.getString("Items.FishingRod.mode").replace("&", "§");
        rodItemChance = config.getString("Items.FishingRod.itemChance").replace("&", "§");
        rodCreatureChance = config.getString("Items.FishingRod.creatureChance").replace("&", "§");
        rodDoubleChance = config.getString("Items.FishingRod.doubleChance").replace("&", "§");
        rodTrophyChance = config.getString("Items.FishingRod.trophyChance").replace("&", "§");
        boostChance = config.getString("Items.FishingRod.boostChance").replace("&", "§");

        Trophy.lockedIcon = config.getString("Trophy.lockedIcon");
        Trophy.unlockedIcon = config.getString("Trophy.unlockedIcon");

        loadRarities();
        loadBaits();
        loadTrophyRarities();
        loadTrophies();
    }

    private void loadTrophies() {
        Set<String> configTrophies = config.getConfigurationSection("Trophy.trophies").getKeys(false);
        for(String trophy : configTrophies) {
            double chance = config.getDouble("Trophy.trophies." + trophy + ".chance");
            Material material = Material.valueOf(config.getString("Trophy.trophies." + trophy + ".material"));
            String name = config.getString("Trophy.trophies." + trophy + ".name").replace("&", "§");
            List<String> lore = config.getStringList("Trophy.trophies." + trophy + ".lore");
            boolean glow = config.getBoolean("Trophy.trophies." + trophy + ".glow");
            Map<TrophyRarity, TrophyEffect> effects = loadTrophyEffects(trophy);
            TrophyCondition condition = loadCondition(trophy);
            trophies.add(new Trophy(trophy, chance, material, name, lore, glow, effects, condition));
        }
    }

    private Map<TrophyRarity, TrophyEffect> loadTrophyEffects(String trophy) {
        Set<String> configEffects = config.getConfigurationSection("Trophy.trophies." + trophy + ".effects.tiers").getKeys(false);
        Map<TrophyRarity, TrophyEffect> effects = new HashMap<>();
        for(String effect : configEffects) {
            double value = config.getDouble("Trophy.trophies." + trophy + ".effects.tiers." + effect + ".value");
            if(config.contains("Trophy.trophies." + trophy + ".effects.effect.addModifierValue")) {
                Attribute attribute = Attribute.valueOf(config.getString("Trophy.trophies." + trophy + ".effects.effect.addModifierValue.attribute"));
                effects.put(trophyRarities.get(effect), new addModifierValueEffect(value, attribute, trophy, effect));
            } else if(config.contains("Trophy.trophies." + trophy + ".effects.effect.addModifierScale")) {
                Attribute attribute = Attribute.valueOf(config.getString("Trophy.trophies." + trophy + ".effects.effect.addModifierScale.attribute"));
                effects.put(trophyRarities.get(effect), new addModifierScaleEffect(value, attribute, trophy, effect));
            }
        }

        return effects;
    }

    private TrophyCondition loadCondition(String trophy) {
        if(config.getString("Trophy.trophies." + trophy + ".condition").equalsIgnoreCase("above")) {
            double coordY = config.getDouble("Trophy.trophies." + trophy + ".y");
            return new AboveCoordCondition(coordY);
        } else if(config.getString("Trophy.trophies." + trophy + ".condition").equalsIgnoreCase("below")) {
            double coordY = config.getDouble("Trophy.trophies." + trophy + ".y");
            return new BelowCoordCondition(coordY);
        } else if(config.getString("Trophy.trophies." + trophy + ".condition").equalsIgnoreCase("attribute")) {
            double value = config.getDouble("Trophy.trophies." + trophy + ".value");
            Attribute attribute = Attribute.valueOf(config.getString("Trophy.trophies." + trophy + ".attribute"));
            return new AttributeCondition(attribute, value);
        } else if(config.getString("Trophy.trophies." + trophy + ".condition").equalsIgnoreCase("biome")) {
            Biome biome = Biome.valueOf(config.getString("Trophy.trophies." + trophy + ".biome"));
            return new BiomeCondition(biome);
        } else if(config.getString("Trophy.trophies." + trophy + ".condition").equalsIgnoreCase("dimension")) {
            World.Environment environment = World.Environment.valueOf(config.getString("Trophy.trophies." + trophy + ".dimension"));
            return new DimensionCondition(environment);
        } else if(config.getString("Trophy.trophies." + trophy + ".condition").equalsIgnoreCase("health")) {
            double percent = config.getDouble("Trophy.trophies." + trophy + ".percent");
            return new HealthCondition(percent);
        } else if(config.getString("Trophy.trophies." + trophy + ".condition").equalsIgnoreCase("offHand")) {
            return new OffHandCondition();
        } else if(config.getString("Trophy.trophies." + trophy + ".condition").equalsIgnoreCase("potion")) {
            PotionEffectType effectType = PotionEffectType.getByName(config.getString("Trophy.trophies." + trophy + ".potion").toUpperCase());
            return new PotionEffectCondition(effectType);
        } else if(config.getString("Trophy.trophies." + trophy + ".condition").equalsIgnoreCase("riding")) {
            EntityType entity = EntityType.valueOf(config.getString("Trophy.trophies." + trophy + ".entity"));
            return new RidingCondition(entity);
        } else if(config.getString("Trophy.trophies." + trophy + ".condition").equalsIgnoreCase("underwater")) {
            return new UnderwaterCondition();
        } else {
            return new AlwaysCondition();
        }
    }

    private void loadTrophyRarities() {
        Set<String> configRarities = config.getConfigurationSection("Trophy.rarities").getKeys(false);
        double totalWeight = 0;
        for(String rarity : configRarities) {
            String name = config.getString("Trophy.rarities." + rarity + ".name").replace("&", "§");;
            double weight = config.getDouble("Trophy.rarities." + rarity + ".weight");
            String color = config.getString("Trophy.rarities." + rarity + ".color").replace("&", "§");
            boolean hideLocked = config.getBoolean("Trophy.rarities." + rarity + ".hideLocked");
            TrophyRarity trophyRarity = new TrophyRarity(rarity, name, weight, color, hideLocked);
            if(config.contains("Trophy.rarities." + rarity + ".broadcast")) {
                trophyRarity.setBroadcast(config.getString("Trophy.rarities." + rarity + ".broadcast").replace("&", "§"));
            }

            if(config.contains("Trophy.rarities." + rarity + ".pity")) {
                trophyRarity.setPity(config.getInt("Trophy.rarities." + rarity + ".pity"));
            }
            trophyRarities.put(rarity, trophyRarity);
            trophyRaritiesList.add(trophyRarity);
            totalWeight += weight;
        }

        TrophyRarity.totalWeight = totalWeight;
    }

    private void loadBaits() {
        Set<String> configBaits = config.getConfigurationSection("Items.Baits").getKeys(false);
        for(String bait : configBaits) {
            String name = config.getString("Items.Baits." + bait + ".name").replace("&", "§");
            Material material = Material.valueOf(config.getString("Items.Baits." + bait + ".material"));
            List<String> lore = config.getStringList("Items.Baits." + bait + ".lore");
            boolean glow = config.getBoolean("Items.Baits." + bait + ".glow");
            Set<BaitEffect> effects = loadEffects("Items.Baits." + bait);
            baits.put(bait, new BaitType(bait, material, name, lore, glow, effects));
        }
    }

    private Set<BaitEffect> loadEffects(String bait) {
        Set<BaitEffect> effects = new HashSet<>();
        Set<String> configEffects = config.getConfigurationSection(bait + ".effects").getKeys(false);
        for(String configEffect : configEffects) {
            String lore = config.getString(bait + ".effects." + configEffect + ".lore").replace("&", "§");
            double value = config.getDouble(bait + ".effects." + configEffect + ".value");
            if(configEffect.toLowerCase().startsWith("itemchance")) {
                effects.add(new ItemChanceEffect(value, lore));
            } else if(configEffect.toLowerCase().startsWith("creaturechance")) {
                effects.add(new CreatureChanceEffect(value, lore));
            } else if(configEffect.toLowerCase().startsWith("doublechance")) {
                effects.add(new DoubleChanceEffect(value, lore));
            } else if(configEffect.toLowerCase().startsWith("rarityboostchance")) {
                String rarity = config.getString(bait + ".effects." + configEffect + ".rarity");
                effects.add(new RarityBoostChanceEffect(value, lore, rarity));
            } else if(configEffect.toLowerCase().startsWith("fishingspeed")) {
                effects.add(new FishingSpeedEffect(value, lore));
            } else if(configEffect.toLowerCase().startsWith("trophychance")) {
                effects.add(new TrophyChanceEffect(value, lore));
            }
        }

        return effects;
    }

    private void loadRarities() {
        Set<String> configRarities = config.getConfigurationSection("Rarities").getKeys(false);
        for(String rarity : configRarities) {
            String name = config.getString("Rarities." + rarity + ".name").replace("&", "§");
            String prefix = config.getString("Rarities." + rarity + ".prefix").replace("&", "§");
            double weight = config.getDouble("Rarities." + rarity + ".weight");
            totalRarityWeight += weight;
            List<String> creatures = config.getStringList("Rarities." + rarity + ".creatures");
            String creatureSpawn = config.getString("Rarities." + rarity + ".creatureSpawn").replace("&", "§");
            PrimarySkillType skill = PrimarySkillType.valueOf(config.getString("Rarities." + rarity + ".mcmmoSkill").toUpperCase());
            int level = config.getInt("Rarities." + rarity + ".mcmmoLevel");
            List<Reward> rewards = getRewards(rarity);
            String broadcast = "";
            if(config.contains("Rarities." + rarity + ".broadcast")) {
                broadcast = config.getString("Rarities." + rarity + ".broadcast").replace("&", "§");
            }
            String title = "";
            if(config.contains("Rarities." + rarity + ".title")) {
                title = config.getString("Rarities." + rarity + ".title").replace("&", "§");
            }
            int fireworks = -1;
            if(config.contains("Rarities." + rarity + ".fireworks")) {
                fireworks = config.getInt("Rarities." + rarity + ".fireworks");
            }
            rarities.add(new FishingRarity(rarity, name, prefix, weight, creatures, creatureSpawn, skill, level, rewards, broadcast, title, fireworks));
        }
    }

    private List<Reward> getRewards(String rarity) {
        List<Reward> finalRewards = new ArrayList<>();
        Set<String> rewards = config.getConfigurationSection("Rarities." + rarity + ".rewards").getKeys(false);
        for(String reward : rewards) {
            String suffix = config.getString("Rarities." + rarity + ".rewards." + reward + ".suffix").replace("&", "§");
            if(config.contains("Rarities." + rarity + ".rewards." + reward + ".command")) {
                finalRewards.add(new RewardCommand(suffix, config.getString("Rarities." + rarity + ".rewards." + reward + ".command")));
            } else if(config.contains("Rarities." + rarity + ".rewards." + reward + ".item")) {
                String itemName = config.getString("Rarities." + rarity + ".rewards." + reward + ".item");
                int itemAmount = config.getInt("Rarities." + rarity + ".rewards." + reward + ".amount");
                ItemStack item;
                try {
                    item = new ItemStack(Material.valueOf(itemName));
                } catch(IllegalArgumentException ex) {
                    item = new ItemStack(HephaestusForge.config.savedItems.get(itemName));
                }

                if(item != null) {
                    item.setAmount(itemAmount);
                    finalRewards.add(new RewardItem(suffix, item));
                }
            }
        }

        return finalRewards;
    }
}
