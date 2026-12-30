package wbe.acuaticLostWealth.listeners;

import com.gmail.nossr50.util.player.UserManager;
import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.core.mobs.MobExecutor;
import io.papermc.paper.event.entity.FishHookStateChangeEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import wbe.acuaticLostWealth.AcuaticLostWealth;
import wbe.acuaticLostWealth.config.BaitType;
import wbe.acuaticLostWealth.config.Trophy;
import wbe.acuaticLostWealth.config.TrophyRarity;
import wbe.acuaticLostWealth.events.CaptureTrophyEvent;
import wbe.acuaticLostWealth.events.PlayerReceiveRewardEvent;
import wbe.acuaticLostWealth.events.RemoveBaitEvent;
import wbe.acuaticLostWealth.items.Bait;
import wbe.acuaticLostWealth.items.TrophyItem;
import wbe.acuaticLostWealth.rarities.FishingRarity;
import wbe.acuaticLostWealth.rarities.Reward;
import wbe.acuaticLostWealth.util.Utilities;

import java.util.Random;
import java.util.UUID;

public class PlayerFishListeners implements Listener {

    private AcuaticLostWealth plugin;

    private Utilities utilities;

    public PlayerFishListeners(AcuaticLostWealth plugin) {
        this.plugin = plugin;
        this.utilities = new Utilities();
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void playSoundOnBite(PlayerFishEvent event) {
        if(!event.getState().equals(PlayerFishEvent.State.BITE)) {
            return;
        }

        Player player = event.getPlayer();
        player.playSound(player.getLocation(), Sound.valueOf(AcuaticLostWealth.config.fishCaughtSound), 1F, 1F);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void applyBait(PlayerFishEvent event) {
        if(!event.getState().equals(PlayerFishEvent.State.FISHING)) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack bait = utilities.searchBait(player);
        if(bait != null) {
            NamespacedKey baitKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "baitType");
            NamespacedKey playerKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "player");
            BaitType type = AcuaticLostWealth.config.baits.get(bait.getItemMeta().getPersistentDataContainer().get(baitKey, PersistentDataType.STRING));
            FishHook fishHook = event.getHook();

            fishHook.getPersistentDataContainer().set(baitKey, PersistentDataType.STRING, type.getId());
            fishHook.getPersistentDataContainer().set(playerKey, PersistentDataType.STRING, player.getUniqueId().toString());
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void applyBaitEffect(FishHookStateChangeEvent event) {
        if(!event.getNewHookState().equals(FishHook.HookState.BOBBING)) {
            return;
        }

        FishHook fishHook = event.getEntity();
        NamespacedKey baitKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "baitType");
        NamespacedKey playerKey = new NamespacedKey(AcuaticLostWealth.getInstance(), "player");

        if(!fishHook.getPersistentDataContainer().has(baitKey)) {
            return;
        }

        if(!fishHook.getPersistentDataContainer().has(playerKey)) {
            return;
        }

        Player player = Bukkit.getPlayer(UUID.fromString(fishHook.getPersistentDataContainer().get(playerKey, PersistentDataType.STRING)));
        BaitType type = AcuaticLostWealth.config.baits.get(fishHook.getPersistentDataContainer().get(baitKey, PersistentDataType.STRING));
        type.activateBaitEffects(fishHook);

        Bait bait = new Bait(type);
        Item item = (Item) fishHook.getWorld().spawnEntity(fishHook.getLocation(), EntityType.ITEM);
        item.setItemStack(bait);
        item.setCanPlayerPickup(false);
        item.setCanMobPickup(false);
        item.getPersistentDataContainer().set(playerKey, PersistentDataType.BOOLEAN, true);
        new BukkitRunnable() {
            @Override
            public void run() {
                item.remove();
            }
        }.runTaskLater(AcuaticLostWealth.getInstance(), 20L);
        plugin.getServer().getPluginManager().callEvent(new RemoveBaitEvent(player, type));
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void getRewardOnFish(PlayerFishEvent event) {

        if(!event.getState().equals(PlayerFishEvent.State.CAUGHT_FISH)) {
            return;
        }

        Random random = new Random();
        Player player = event.getPlayer();
        double creatureChance = utilities.getPlayerCreatureChance(player, event.getHook());
        double itemChance = utilities.getPlayerItemChance(player, event.getHook());
        double doubleChance = utilities.getPlayerDoubleChance(player, event.getHook());
        double trophyChance = utilities.getPlayerTrophyChance(player, event.getHook());

        if(random.nextDouble(100) + 1 <= trophyChance) {
            Trophy trophy = utilities.calculateTrophy(player);
            TrophyRarity rarity = utilities.calculateTrophyRarityPity(player, trophy);
            rarity = rarity == null ? utilities.calculateTrophyRarity() : rarity;
            TrophyItem trophyItem = new TrophyItem(trophy, rarity);

            if(event.getCaught() instanceof Item reward) {
                reward.setItemStack(trophyItem);
                reward.setOwner(player.getUniqueId());
                player.playSound(player.getLocation(), Sound.valueOf(AcuaticLostWealth.config.trophyCaughtSound), 1F, 1F);
            }

            plugin.getServer().getPluginManager().callEvent(new CaptureTrophyEvent(player, trophy, rarity, 1));

            return;
        }

        if(random.nextDouble(100) + 1 <= creatureChance) {
            boolean doubleReward = false;
            if(random.nextDouble(100) + 1 <= doubleChance) {
                doubleReward = true;
            }

            if(spawnCreature(event, player, event.getHook(), doubleReward)) {
                return;
            }
        }

        if(random.nextDouble(100 ) + 1 <= itemChance) {
            boolean doubleReward = false;
            if(random.nextDouble(100) + 1 <= doubleChance) {
                doubleReward = true;
            }

            giveReward(event, player, event.getHook(), doubleReward);
        }
    }

    private boolean spawnCreature(PlayerFishEvent event, Player player, FishHook hook, boolean doubleReward) {
        FishingRarity rarity = utilities.calculateRarity(player, hook);
        if(UserManager.getPlayer(player).getSkillLevel(rarity.getSkill()) < rarity.getSkillLevel()) {
            return false;
        }

        if(!player.hasPermission("acuaticlostwealth.creatures." + rarity.getInternalName())) {
            return false;
        }

        String mob = utilities.getRandomCreature(rarity);
        Location location = event.getHook().getLocation().add(0, 1, 0);
        MobExecutor mobExecutor = MythicBukkit.inst().getMobManager();
        MythicMob mythicMob = mobExecutor.getMythicMob(mob).get();
        mobExecutor.spawnMob(mob, location);
        if(doubleReward) {
            player.sendMessage(AcuaticLostWealth.messages.doubleDrop);
            player.playSound(player.getLocation(), Sound.valueOf(AcuaticLostWealth.config.doubleDropSound), 1F, 1F);
            mobExecutor.spawnMob(mob, location);
        }

        String message = rarity.getCreatureSpawn().replace("%creature%", mythicMob.getDisplayName().get());
        player.sendMessage(message);
        if(event.getCaught() instanceof Item) {
            event.getCaught().remove();
        }
        return true;
    }

    private void giveReward(PlayerFishEvent event, Player player, FishHook hook, boolean doubleReward) {
        FishingRarity rarity = utilities.calculateRarity(player, hook);
        Reward reward = utilities.getRandomReward(rarity);
        if(!rarity.getBroadcast().isEmpty()) {
            Bukkit.getServer().broadcastMessage(rarity.getBroadcast().replace("%player%", player.getName()));
        }

        if(!rarity.getTitle().isEmpty()) {
            player.sendTitle(rarity.getTitle(), "", 10, 70, 20);
        }

        if(rarity.getFireworks() != -1) {
            for(int i=0;i<rarity.getFireworks();i++) {
                Firework firework = (Firework) player.getWorld().spawnEntity(player.getLocation(), EntityType.FIREWORK_ROCKET);
                firework.setFireworkMeta(utilities.getRandomFirework(firework));
            }
        }

        if(doubleReward) {
            player.sendMessage(AcuaticLostWealth.messages.doubleDrop);
            player.playSound(player.getLocation(), Sound.valueOf(AcuaticLostWealth.config.doubleDropSound), 1F, 1F);
        }

        reward.giveReward(player, event, doubleReward);
        String message = rarity.getPrefix() + reward.getSuffix();
        player.sendMessage(message);
        plugin.getServer().getPluginManager().callEvent(new PlayerReceiveRewardEvent(player, rarity, reward));
    }
}
