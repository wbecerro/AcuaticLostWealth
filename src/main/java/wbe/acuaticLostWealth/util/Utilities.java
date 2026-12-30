package wbe.acuaticLostWealth.util;

import org.bukkit.*;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import wbe.acuaticLostWealth.AcuaticLostWealth;
import wbe.acuaticLostWealth.config.PlayerTrophy;
import wbe.acuaticLostWealth.config.Trophy;
import wbe.acuaticLostWealth.config.TrophyRarity;
import wbe.acuaticLostWealth.rarities.FishingRarity;
import wbe.acuaticLostWealth.rarities.Reward;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class Utilities {

    public Utilities() {

    }

    public void savePlayerData(Player player) {
        try {
            File playerFile = new File(
                    AcuaticLostWealth.getInstance().getDataFolder(), "saves/" + player.getUniqueId() + ".yml"
            );
            boolean fileCreated = playerFile.createNewFile();
            FileConfiguration playerConfig = YamlConfiguration.loadConfiguration(playerFile);
            List<PlayerTrophy> trophies = AcuaticLostWealth.playerTrophies.get(player);
            if(trophies == null || trophies.isEmpty()) {
                playerConfig.createSection("trophies");
                trophies = createEmptyTrophyInfo();
            }

            trophies.forEach(trophy -> {
                String trophyId = trophy.getTrophy().getId();
                for(TrophyRarity rarity : AcuaticLostWealth.config.trophyRaritiesList) {
                    playerConfig.set("trophies." + trophyId + ".rarities." + rarity.getId(), trophy.getUnlockedTrophies().get(rarity));
                }

                playerConfig.set("trophies." + trophyId + ".catches", trophy.getCatches());
            });

            playerConfig.save(playerFile);
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Error while saving the " + player.getName() + " data.");
        }
    }

    public void loadPlayerData(Player player) {
        File playerFile = new File(
                AcuaticLostWealth.getInstance().getDataFolder(), "saves/" + player.getUniqueId() + ".yml"
        );
        ArrayList<PlayerTrophy> trophies = new ArrayList<>();
        if(!playerFile.exists()) {
            AcuaticLostWealth.playerTrophies.put(player, createEmptyTrophyInfo());
            return;
        }

        FileConfiguration playerConfig = YamlConfiguration.loadConfiguration(playerFile);
        if(playerConfig.getKeys(false).isEmpty()) {
            AcuaticLostWealth.playerTrophies.put(player, createEmptyTrophyInfo());
            return;
        }

        Set<String> trophyIds = playerConfig.getConfigurationSection("trophies").getKeys(false);
        for(String trophyId : trophyIds) {
            Trophy trophy = searchTrophy(trophyId);
            if(trophy == null) {
                continue;
            }

            Map<TrophyRarity, Boolean> unlockedTrophies = new HashMap<>();
            Set<String> rarities = playerConfig.getConfigurationSection("trophies." + trophyId + ".rarities").getKeys(false);
            for(String rarity : rarities) {
                unlockedTrophies.put(AcuaticLostWealth.config.trophyRarities.get(rarity),
                        playerConfig.getBoolean("trophies." + trophyId + ".rarities." + rarity));
            }
            int catches = playerConfig.getInt("trophies." + trophyId + ".catches");

            PlayerTrophy playerTrophy = new PlayerTrophy(trophy, unlockedTrophies, catches);
            trophies.add(playerTrophy);
        }

        AcuaticLostWealth.playerTrophies.put(player, trophies);
    }

    public List<PlayerTrophy> createEmptyTrophyInfo() {
        List<PlayerTrophy> trophyInfo = new ArrayList<>();

        for(Trophy trophy : AcuaticLostWealth.config.trophies) {
            Map<TrophyRarity, Boolean> unlockedTrophies = new HashMap<>();
            for(TrophyRarity rarity : AcuaticLostWealth.config.trophyRaritiesList) {
                unlockedTrophies.put(rarity, false);
            }

            trophyInfo.add(new PlayerTrophy(trophy, unlockedTrophies, 0));
        }

        return trophyInfo;
    }

    public Trophy searchTrophy(String id) {
        for(Trophy trophy : AcuaticLostWealth.config.trophies) {
            if(trophy.getId().equalsIgnoreCase(id)) {
                return trophy;
            }
        }

        return null;
    }

    public PlayerTrophy searchPlayerTrophy(Player player, Trophy trophy) {
        for(PlayerTrophy playerTrophy : AcuaticLostWealth.playerTrophies.get(player)) {
            if(playerTrophy.getTrophy().getId().equalsIgnoreCase(trophy.getId())) {
                return playerTrophy;
            }
        }

        return null;
    }

    public ItemStack changeRodMode(ItemStack rod, double itemChance, double creatureChance, String mode) {
        int modeLine = findLine(rod, AcuaticLostWealth.config.rodMode.split(":")[0]);
        int itemChanceLine = findLine(rod, AcuaticLostWealth.config.rodItemChance.split(":")[0]);
        int creatureChanceLine = findLine(rod, AcuaticLostWealth.config.rodCreatureChance.split(":")[0]);

        ItemMeta meta = rod.getItemMeta();
        List<String> lore = meta.getLore();

        lore.set(modeLine, AcuaticLostWealth.config.rodMode.replace("%mode%", mode));
        lore.set(itemChanceLine, AcuaticLostWealth.config.rodItemChance
                .replace("%item_chance%", String.valueOf(itemChance)));
        lore.set(creatureChanceLine, AcuaticLostWealth.config.rodCreatureChance
                .replace("%creature_chance%", String.valueOf(creatureChance)));

        meta.setLore(lore);
        rod.setItemMeta(meta);

        return rod;
    }

    public double getPlayerCreatureChance(Player player, FishHook hook) {
        double chance = AcuaticLostWealth.config.baseCreatureChance;

        PlayerInventory inventory = player.getInventory();
        ItemStack mainHand = inventory.getItemInMainHand();
        ItemStack offHand = inventory.getItemInOffHand();
        ItemStack[] armor = inventory.getArmorContents();

        if(!mainHand.getType().equals(Material.AIR)) {
            chance += getItemCreatureChance(mainHand);
        }

        if(!offHand.getType().equals(Material.AIR)) {
            chance += getItemCreatureChance(offHand);
        }

        for(ItemStack item : armor) {
            if(item == null) {
                continue;
            }
            chance += getItemCreatureChance(item);
        }

        NamespacedKey baseCreatureKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "baseCreatureChance");
        if(player.getPersistentDataContainer().has(baseCreatureKey)) {
            chance += player.getPersistentDataContainer().get(baseCreatureKey, PersistentDataType.DOUBLE);
        }

        if(hook != null) {
            if(hook.getPersistentDataContainer().has(baseCreatureKey)) {
                chance += hook.getPersistentDataContainer().get(baseCreatureKey, PersistentDataType.DOUBLE);
            }
        }

        return chance;
    }

    private double getItemCreatureChance(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if(meta == null) {
            return 0;
        }

        // Caso de caña
        NamespacedKey modeKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "ALWFishingMode");
        if(meta.getPersistentDataContainer().has(modeKey)) {
            int mode = meta.getPersistentDataContainer().get(modeKey, PersistentDataType.INTEGER);
            if(mode == 1) {
                NamespacedKey baseCreatureKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "baseCreatureChance");
                return meta.getPersistentDataContainer().get(baseCreatureKey, PersistentDataType.DOUBLE);
            } else {
                NamespacedKey alteredCreatureKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "alteredCreatureChance");
                return meta.getPersistentDataContainer().get(alteredCreatureKey, PersistentDataType.DOUBLE);
            }
        }

        // Caso general
        NamespacedKey baseCreatureKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "baseCreatureChance");
        if(meta.getPersistentDataContainer().has(baseCreatureKey)) {
            return meta.getPersistentDataContainer().get(baseCreatureKey, PersistentDataType.DOUBLE);
        }

        return 0;
    }

    public double getPlayerItemChance(Player player, FishHook hook) {
        double chance = AcuaticLostWealth.config.baseItemChance;

        PlayerInventory inventory = player.getInventory();
        ItemStack mainHand = inventory.getItemInMainHand();
        ItemStack offHand = inventory.getItemInOffHand();
        ItemStack[] armor = inventory.getArmorContents();

        if(!mainHand.getType().equals(Material.AIR)) {
            chance += getItemItemChance(mainHand);
        }

        if(!offHand.getType().equals(Material.AIR)) {
            chance += getItemItemChance(offHand);
        }

        for(ItemStack item : armor) {
            if(item == null) {
                continue;
            }
            chance += getItemItemChance(item);
        }

        NamespacedKey baseItemKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "baseItemChance");
        if(player.getPersistentDataContainer().has(baseItemKey)) {
            chance += player.getPersistentDataContainer().get(baseItemKey, PersistentDataType.DOUBLE);
        }

        if(hook != null) {
            if(hook.getPersistentDataContainer().has(baseItemKey)) {
                chance += hook.getPersistentDataContainer().get(baseItemKey, PersistentDataType.DOUBLE);
            }
        }

        return chance;
    }

    private double getItemItemChance(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if(meta == null) {
            return 0;
        }

        // Caso de caña
        NamespacedKey modeKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "ALWFishingMode");
        if(meta.getPersistentDataContainer().has(modeKey)) {
            int mode = meta.getPersistentDataContainer().get(modeKey, PersistentDataType.INTEGER);
            if(mode == 1) {
                NamespacedKey baseItemKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "baseItemChance");
                return meta.getPersistentDataContainer().get(baseItemKey, PersistentDataType.DOUBLE);
            } else {
                NamespacedKey alteredItemKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "alteredItemChance");
                return meta.getPersistentDataContainer().get(alteredItemKey, PersistentDataType.DOUBLE);
            }
        }

        // Caso general
        NamespacedKey baseItemKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "baseItemChance");
        if(meta.getPersistentDataContainer().has(baseItemKey)) {
            return meta.getPersistentDataContainer().get(baseItemKey, PersistentDataType.DOUBLE);
        }

        return 0;
    }

    public double getPlayerDoubleChance(Player player, FishHook hook) {
        double chance = AcuaticLostWealth.config.baseDoubleDropChance;

        PlayerInventory inventory = player.getInventory();
        ItemStack mainHand = inventory.getItemInMainHand();
        ItemStack offHand = inventory.getItemInOffHand();
        ItemStack[] armor = inventory.getArmorContents();

        if(!mainHand.getType().equals(Material.AIR)) {
            chance += getItemDoubleChance(mainHand);
        }

        if(!offHand.getType().equals(Material.AIR)) {
            chance += getItemDoubleChance(offHand);
        }

        for(ItemStack item : armor) {
            if(item == null) {
                continue;
            }
            chance += getItemDoubleChance(item);
        }

        NamespacedKey baseDoubleKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "baseDoubleChance");
        if(player.getPersistentDataContainer().has(baseDoubleKey)) {
            chance += player.getPersistentDataContainer().get(baseDoubleKey, PersistentDataType.DOUBLE);
        }

        if(hook != null) {
            if(hook.getPersistentDataContainer().has(baseDoubleKey)) {
                chance += hook.getPersistentDataContainer().get(baseDoubleKey, PersistentDataType.DOUBLE);
            }
        }

        return chance;
    }

    private double getItemDoubleChance(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if(meta == null) {
            return 0;
        }

        // Caso general
        NamespacedKey baseDoubleKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "baseDoubleChance");
        if(meta.getPersistentDataContainer().has(baseDoubleKey)) {
            return meta.getPersistentDataContainer().get(baseDoubleKey, PersistentDataType.DOUBLE);
        }

        return 0;
    }

    public double getPlayerBoostedChance(FishingRarity rarity, Player player, FishHook hook) {
        double chance = 0;

        PlayerInventory inventory = player.getInventory();
        ItemStack mainHand = inventory.getItemInMainHand();
        ItemStack offHand = inventory.getItemInOffHand();
        ItemStack[] armor = inventory.getArmorContents();

        if(!mainHand.getType().equals(Material.AIR)) {
            chance += getItemBoostedChance(rarity, mainHand);
        }

        if(!offHand.getType().equals(Material.AIR)) {
            chance += getItemBoostedChance(rarity, offHand);
        }

        for(ItemStack item : armor) {
            if(item == null) {
                continue;
            }
            chance += getItemBoostedChance(rarity, item);
        }

        NamespacedKey boostedKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "boostRarity" + rarity.getInternalName());
        if(player.getPersistentDataContainer().has(boostedKey)) {
            chance += player.getPersistentDataContainer().get(boostedKey, PersistentDataType.DOUBLE);
        }

        if(hook != null) {
            if(hook.getPersistentDataContainer().has(boostedKey)) {
                chance += hook.getPersistentDataContainer().get(boostedKey, PersistentDataType.DOUBLE);
            }
        }

        return chance;
    }

    private double getItemBoostedChance(FishingRarity rarity, ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if(meta == null) {
            return 0;
        }

        NamespacedKey boostedKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "boostRarity" + rarity.getInternalName());
        if(meta.getPersistentDataContainer().has(boostedKey)) {
            return meta.getPersistentDataContainer().get(boostedKey, PersistentDataType.DOUBLE);
        }

        return 0;
    }

    public double getPlayerTrophyChance(Player player, FishHook hook) {
        double chance = AcuaticLostWealth.config.baseTrophyChance;

        PlayerInventory inventory = player.getInventory();
        ItemStack mainHand = inventory.getItemInMainHand();
        ItemStack offHand = inventory.getItemInOffHand();
        ItemStack[] armor = inventory.getArmorContents();

        if(!mainHand.getType().equals(Material.AIR)) {
            chance += getItemTrophyChance(mainHand);
        }

        if(!offHand.getType().equals(Material.AIR)) {
            chance += getItemTrophyChance(offHand);
        }

        for(ItemStack item : armor) {
            if(item == null) {
                continue;
            }
            chance += getItemTrophyChance(item);
        }

        NamespacedKey baseTrophyKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "trophyChance");
        if(player.getPersistentDataContainer().has(baseTrophyKey)) {
            chance += player.getPersistentDataContainer().get(baseTrophyKey, PersistentDataType.DOUBLE);
        }

        if(hook != null) {
            if(hook.getPersistentDataContainer().has(baseTrophyKey)) {
                chance += hook.getPersistentDataContainer().get(baseTrophyKey, PersistentDataType.DOUBLE);
            }
        }

        return chance;
    }

    private double getItemTrophyChance(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if(meta == null) {
            return 0;
        }

        // Caso general
        NamespacedKey baseTrophyKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "trophyChance");
        if(meta.getPersistentDataContainer().has(baseTrophyKey)) {
            return meta.getPersistentDataContainer().get(baseTrophyKey, PersistentDataType.DOUBLE);
        }

        return 0;
    }

    public FishingRarity calculateRarity(Player player, FishHook hook) {
        Random random = new Random();
        double randomNumber = random.nextDouble(calculateTotalWeightUsingBoosts(player, hook));
        double weight = 0;
        List<FishingRarity> rarities = AcuaticLostWealth.config.rarities;

        for(FishingRarity rarity : rarities) {
            weight += rarity.getWeight() + getBoostedAmount(rarity, getPlayerBoostedChance(rarity, player, hook));
            if(randomNumber < weight) {
                return rarity;
            }
        }

        return rarities.get(rarities.size() - 1);
    }

    private double calculateTotalWeightUsingBoosts(Player player, FishHook hook) {
        double totalWeight = AcuaticLostWealth.config.totalRarityWeight;
        for(FishingRarity rarity : AcuaticLostWealth.config.rarities) {
            double boostedAmount = getBoostedAmount(rarity, getPlayerBoostedChance(rarity, player, hook));
            totalWeight += boostedAmount;
        }

        return totalWeight;
    }

    public String getRandomCreature(FishingRarity rarity) {
        Random random = new Random();
        return rarity.getCreatures().get(random.nextInt(rarity.getCreatures().size()));
    }

    public Reward getRandomReward(FishingRarity rarity) {
        List<Reward> rewards = rarity.getRewards();
        Random random = new Random();

        return rewards.get(random.nextInt(rewards.size()));
    }

    /**
     * Método para añadir probabilidad de objetos, criaturas, doble recompensa o rareza mejorada a un jugador.
     *
     * @param player Jugador al que añadir
     * @param chance Probabiliad a añadir
     * @param type Tipo de probabilidad 0 -> objetos, 1 -> criaturas, 2 -> doble, 3 -> rareza mejorada
     * @param rarity Parámetro exclusivo para el uso de rareza mejorada
     */
    public void addChanceToPlayer(Entity player, double chance, int type, String rarity) {
        NamespacedKey key = switch (type) {
            case 0 -> new NamespacedKey(AcuaticLostWealth.getInstance(), "baseItemChance");
            case 1 -> new NamespacedKey(AcuaticLostWealth.getInstance(), "baseCreatureChance");
            case 2 -> new NamespacedKey(AcuaticLostWealth.getInstance(), "baseDoubleChance");
            case 3 -> new NamespacedKey(AcuaticLostWealth.getInstance(), "boostRarity" + rarity);
            default -> new NamespacedKey(AcuaticLostWealth.getInstance(), "trophyChance");
        };

        if(player.getPersistentDataContainer().has(key)) {
            double playerChance = player.getPersistentDataContainer().get(key, PersistentDataType.DOUBLE);
            playerChance += chance;
            player.getPersistentDataContainer().set(key, PersistentDataType.DOUBLE, playerChance);
        } else {
            player.getPersistentDataContainer().set(key, PersistentDataType.DOUBLE, chance);
        }
    }

    /**
     * Método para quitar probabilidad de objetos, criaturas, doble recompensa o rareza mejorada a un jugador.
     *
     * @param player Jugador al que quitar
     * @param chance Probabiliad a quitar
     * @param type Tipo de probabilidad 0 -> objetos, 1 -> criaturas, 2 -> doble, 3 -> rareza mejorada
     * @param rarity Parámetro exclusivo para el uso de rareza mejorada
     */
    public void removeChanceFromPlayer(Entity player, double chance, int type, String rarity) {
        NamespacedKey key = switch (type) {
            case 0 -> new NamespacedKey(AcuaticLostWealth.getInstance(), "baseItemChance");
            case 1 -> new NamespacedKey(AcuaticLostWealth.getInstance(), "baseCreatureChance");
            case 2 -> new NamespacedKey(AcuaticLostWealth.getInstance(), "baseDoubleChance");
            case 3 -> new NamespacedKey(AcuaticLostWealth.getInstance(), "boostRarity" + rarity);
            default -> new NamespacedKey(AcuaticLostWealth.getInstance(), "trophyChance");
        };

        if(!player.getPersistentDataContainer().has(key)) {
            return;
        }

        double playerChance = player.getPersistentDataContainer().get(key, PersistentDataType.DOUBLE);
        playerChance -= chance;
        player.getPersistentDataContainer().set(key, PersistentDataType.DOUBLE, playerChance);
    }

    public void addDoubleDropChance(ItemStack item, double chance) {
        NamespacedKey baseDoubleKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "baseDoubleChance");
        String loreLine = AcuaticLostWealth.config.rodDoubleChance
                .replace("%double_chance%", String.valueOf(chance));
        ItemMeta meta = item.getItemMeta();

        if(meta == null) {
            meta = Bukkit.getItemFactory().getItemMeta(item.getType());
        }

        List<String> lore = new ArrayList<>();
        if(meta.hasLore()) {
            lore = meta.getLore();
        }

        lore.add(loreLine);
        meta.setLore(lore);

        meta.getPersistentDataContainer().set(baseDoubleKey, PersistentDataType.DOUBLE, chance);
        item.setItemMeta(meta);
    }

    public void addItemChance(ItemStack item, double chance) {
        NamespacedKey baseDoubleKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "baseItemChance");
        String loreLine = AcuaticLostWealth.config.rodItemChance
                .replace("%item_chance%", String.valueOf(chance));
        ItemMeta meta = item.getItemMeta();

        if(meta == null) {
            meta = Bukkit.getItemFactory().getItemMeta(item.getType());
        }

        List<String> lore = new ArrayList<>();
        if(meta.hasLore()) {
            lore = meta.getLore();
        }

        lore.add(loreLine);
        meta.setLore(lore);

        meta.getPersistentDataContainer().set(baseDoubleKey, PersistentDataType.DOUBLE, chance);
        item.setItemMeta(meta);
    }

    public void addCreatureChance(ItemStack item, double chance) {
        NamespacedKey baseDoubleKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "baseCreatureChance");
        String loreLine = AcuaticLostWealth.config.rodCreatureChance
                .replace("%creature_chance%", String.valueOf(chance));
        ItemMeta meta = item.getItemMeta();

        if(meta == null) {
            meta = Bukkit.getItemFactory().getItemMeta(item.getType());
        }

        List<String> lore = new ArrayList<>();
        if(meta.hasLore()) {
            lore = meta.getLore();
        }

        lore.add(loreLine);
        meta.setLore(lore);

        meta.getPersistentDataContainer().set(baseDoubleKey, PersistentDataType.DOUBLE, chance);
        item.setItemMeta(meta);
    }

    public void addTrophyChance(ItemStack item, double chance) {
        NamespacedKey trophyChanceKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "trophyChance");
        String loreLine = AcuaticLostWealth.config.rodTrophyChance
                .replace("%trophy_chance%", String.valueOf(chance));
        ItemMeta meta = item.getItemMeta();

        if(meta == null) {
            meta = Bukkit.getItemFactory().getItemMeta(item.getType());
        }

        List<String> lore = new ArrayList<>();
        if(meta.hasLore()) {
            lore = meta.getLore();
        }

        lore.add(loreLine);
        meta.setLore(lore);

        meta.getPersistentDataContainer().set(trophyChanceKey, PersistentDataType.DOUBLE, chance);
        item.setItemMeta(meta);
    }

    public void addBoostRarityChance(ItemStack item, double chance, String rarityName) {
        FishingRarity rarity = getRarityByName(rarityName);
        NamespacedKey boostedKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "boostRarity" + rarity.getInternalName());
        String loreLine = AcuaticLostWealth.config.boostChance
                .replace("%boost_chance%", String.valueOf((int) (chance * 100)))
                .replace("%rarity%", rarity.getName());
        ItemMeta meta = item.getItemMeta();

        if(meta == null) {
            meta = Bukkit.getItemFactory().getItemMeta(item.getType());
        }

        List<String> lore = new ArrayList<>();
        if(meta.hasLore()) {
            lore = meta.getLore();
        }

        lore.add(loreLine);
        meta.setLore(lore);

        meta.getPersistentDataContainer().set(boostedKey, PersistentDataType.DOUBLE, chance);
        item.setItemMeta(meta);
    }

    private FishingRarity getRarityByName(String name) {
        for(FishingRarity rarity : AcuaticLostWealth.config.rarities) {
            if(rarity.getInternalName().equalsIgnoreCase(name)) {
                return rarity;
            }
        }

        return null;
    }

    public FireworkMeta getRandomFirework(Firework firework) {
        Random random = new Random();
        FireworkMeta meta = firework.getFireworkMeta();
        meta.setPower(random.nextInt(3) + 1);
        meta.addEffect(FireworkEffect.builder()
                .with(getRandomFireworkType())
                .flicker(random.nextBoolean())
                .trail(random.nextBoolean())
                .withColor(Color.fromRGB(random.nextInt(255), random.nextInt(255), random.nextInt(255)))
                .withColor(Color.fromRGB(random.nextInt(255), random.nextInt(255), random.nextInt(255)))
                .withFade(Color.fromRGB(random.nextInt(255), random.nextInt(255), random.nextInt(255)))
                .build());
        return meta;
    }

    public ItemStack searchBait(Player player) {
        PlayerInventory inventory = player.getInventory();
        NamespacedKey baitKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "baitType");

        for(ItemStack item : inventory.getContents()) {
            if(item == null || item.getType().equals(Material.AIR)) {
                continue;
            }

            if(item.getItemMeta() == null) {
                continue;
            }

            if(item.getItemMeta().getPersistentDataContainer().has(baitKey)) {
                return item;
            }
        }

        return null;
    }

    public TrophyRarity calculateTrophyRarity() {
        Random random = new Random();
        double randomNumber = random.nextDouble(TrophyRarity.totalWeight);
        double weight = 0;
        TrophyRarity last = null;

        for(TrophyRarity rarity : AcuaticLostWealth.config.trophyRarities.values()) {
            weight += rarity.getWeight();
            if(randomNumber < weight) {
                return rarity;
            }
            last = rarity;
        }

        return last;
    }

    public TrophyRarity calculateTrophyRarityPity(Player player, Trophy trophy) {
        PlayerTrophy playerTrophy =  searchPlayerTrophy(player, trophy);
        for(TrophyRarity rarity : playerTrophy.getUnlockedTrophies().keySet()) {
            if(rarity.getPity() > 0 && playerTrophy.getCatches() == rarity.getPity()) {
                return rarity;
            }
        }

        return null;
    }

    public Trophy calculateTrophy(Player player) {
        Random random = new Random();
        for(Trophy trophy : AcuaticLostWealth.config.trophies) {
            if(!trophy.getCondition().areConditionsMet(player)) {
                continue;
            }

            if(random.nextDouble(100) < trophy.getChance()) {
                return trophy;
            }
        }

        return null;
    }

    private double getBoostedAmount(FishingRarity boostedRarity, double percent) {
        double booster = 1 + percent;
        double newWeight = boostedRarity.getWeight() * booster;
        return newWeight - boostedRarity.getWeight();
    }

    public String showRarityChance(String rarityName, Player player, FishHook hook) {
        FishingRarity rarity = getRarityByName(rarityName);
        double totalWeight = calculateTotalWeightUsingBoosts(player, hook);
        double rarityWeight = rarity.getWeight();

        double boostPercent = getPlayerBoostedChance(rarity, player, hook);
        double boostedAmount = getBoostedAmount(rarity, boostPercent);
        rarityWeight += boostedAmount;

        double finalChance = rarityWeight / totalWeight * 100;
        return String.format("%.2f", finalChance);
    }

    private FireworkEffect.Type getRandomFireworkType() {
        Random random = new Random();
        return FireworkEffect.Type.values()[random.nextInt(FireworkEffect.Type.values().length)];
    }

    private int findLine(ItemStack item, String line) {
        List<String> lore = item.getItemMeta().getLore();
        int size = lore.size();
        for(int i=0;i<size;i++) {
            if(lore.get(i).contains(line)) {
                return i;
            }
        }

        return -1;
    }

    public AttributeModifier searchModifier(Collection<AttributeModifier> modifiers, NamespacedKey key) {
        for(AttributeModifier modifier : modifiers) {
            if(modifier.getKey().equals(key)) {
                return modifier;
            }
        }

        return null;
    }
}
