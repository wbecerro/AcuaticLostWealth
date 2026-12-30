package wbe.acuaticLostWealth.util;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import wbe.acuaticLostWealth.AcuaticLostWealth;

public class Scheduler {

    private static AcuaticLostWealth plugin;

    public static void startSchedulers() {
        plugin = AcuaticLostWealth.getInstance();
        startDataSaveScheduler();
    }

    private static void startDataSaveScheduler() {
        Bukkit.getServer().getScheduler().scheduleSyncRepeatingTask(plugin, new Runnable() {
            @Override
            public void run() {
                for(Player player : AcuaticLostWealth.playerTrophies.keySet()) {
                    AcuaticLostWealth.utilities.savePlayerData(player);
                }
            }
        }, 10L, 60 * 5 * 20L);
    }
}
