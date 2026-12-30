package wbe.acuaticLostWealth;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import wbe.acuaticLostWealth.commands.CommandListener;
import wbe.acuaticLostWealth.commands.TabListener;
import wbe.acuaticLostWealth.config.*;
import wbe.acuaticLostWealth.listeners.EventListeners;
import wbe.acuaticLostWealth.papi.PapiExtension;
import wbe.acuaticLostWealth.util.Scheduler;
import wbe.acuaticLostWealth.util.Utilities;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class AcuaticLostWealth extends JavaPlugin {

    private FileConfiguration configuration;

    private PapiExtension papiExtension;

    private final CommandListener commandListener = new CommandListener(this);

    private final TabListener tabListener = new TabListener();

    private final EventListeners eventListeners = new EventListeners(this);

    public static Config config;

    public static Messages messages;

    public static Map<Player, List<PlayerTrophy>> playerTrophies = new HashMap<>();

    public static Utilities utilities = new Utilities();

    @Override
    public void onEnable() {
        if(Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            papiExtension = new PapiExtension();
            papiExtension.register();
        }
        saveDefaultConfig();
        getLogger().info("AcuaticLostWealth enabled correctly");
        reloadConfiguration();
        config = new Config(configuration);

        getCommand("acuaticlostwealth").setExecutor(this.commandListener);
        getCommand("acuaticlostwealth").setTabCompleter(this.tabListener);
        this.eventListeners.initializeListeners();
        Scheduler.startSchedulers();
    }

    @Override
    public void onDisable() {
        getServer().getScheduler().cancelTasks(this);
        reloadConfig();
        getLogger().info("AcuaticLostWealth disabled correctly");
        for(Player player : playerTrophies.keySet()) {
            utilities.savePlayerData(player);
        }

        for(Player player : playerTrophies.keySet()) {
            for(PlayerTrophy playerTrophy : playerTrophies.get(player)) {
                for(Map.Entry<TrophyRarity, Boolean> entry : playerTrophy.getUnlockedTrophies().entrySet()) {
                    if(entry.getValue()) {
                        playerTrophy.getTrophy().getEffects().get(entry.getKey()).deactivateEffect(player);
                    }
                }
            }
        }
    }

    public static AcuaticLostWealth getInstance() {
        return getPlugin(AcuaticLostWealth.class);
    }

    public void reloadConfiguration() {
        if(!new File(getDataFolder(), "config.yml").exists()) {
            saveDefaultConfig();
        }
        new File(getDataFolder(), "saves").mkdir();
        for(Player player : playerTrophies.keySet()) {
            utilities.savePlayerData(player);
        }

        reloadConfig();
        configuration = getConfig();
        config = new Config(configuration);
        messages = new Messages(configuration);

        for(Player player : playerTrophies.keySet()) {
            utilities.loadPlayerData(player);
        }
    }
}
