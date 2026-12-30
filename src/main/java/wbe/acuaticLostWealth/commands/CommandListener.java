package wbe.acuaticLostWealth.commands;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import wbe.acuaticLostWealth.AcuaticLostWealth;
import wbe.acuaticLostWealth.config.PlayerTrophy;
import wbe.acuaticLostWealth.config.Trophy;
import wbe.acuaticLostWealth.config.TrophyRarity;
import wbe.acuaticLostWealth.items.Bait;
import wbe.acuaticLostWealth.items.FishingRod;
import wbe.acuaticLostWealth.items.TrophyItem;
import wbe.acuaticLostWealth.util.Utilities;

public class CommandListener implements CommandExecutor {

    private AcuaticLostWealth plugin;

    private Utilities utilities;

    public CommandListener(AcuaticLostWealth plugin) {
        this.plugin = plugin;
        this.utilities = new Utilities();
    }
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (cmd.getName().equalsIgnoreCase("AcuaticLostWealth")) {
            Player player = null;
            if(sender instanceof Player) {
                player = (Player) sender;
            }
            if(args.length == 0 || args[0].equalsIgnoreCase("help")) {
                if(!sender.hasPermission("acuaticlostwealth.command.help")) {
                    sender.sendMessage(AcuaticLostWealth.messages.noPermission);
                    return false;
                }

                for(String line : AcuaticLostWealth.messages.help) {
                    sender.sendMessage(line.replace("&", "§"));
                }
            } else if(args[0].equalsIgnoreCase("rod")) {
                if(!sender.hasPermission("acuaticlostwealth.command.rod")) {
                    player.sendMessage(AcuaticLostWealth.messages.noPermission);
                    return false;
                }

                if(args.length < 5) {
                    sender.sendMessage(AcuaticLostWealth.messages.notEnoughArgs);
                    sender.sendMessage(AcuaticLostWealth.messages.rodArguments);
                    return false;
                }

                double baseItemChance = Integer.parseInt(args[1]);
                double baseCreatureChance = Integer.parseInt(args[2]);
                double alteredItemChance = Integer.parseInt(args[3]);
                double alteredCreatureChance = Integer.parseInt(args[4]);
                FishingRod fishingRod = new FishingRod(plugin, baseItemChance, baseCreatureChance,
                        alteredItemChance, alteredCreatureChance);
                if(args.length > 5) {
                    player = Bukkit.getPlayer(args[5]);
                    if(player.getInventory().firstEmpty() == -1) {
                        player.getWorld().dropItem(player.getLocation(), fishingRod);
                    } else {
                        player.getInventory().addItem(fishingRod);
                    }
                    player.sendMessage(AcuaticLostWealth.messages.rodGiven);
                } else {
                    if(player.getInventory().firstEmpty() == -1) {
                        player.getWorld().dropItem(player.getLocation(), fishingRod);
                    } else {
                        player.getInventory().addItem(fishingRod);
                    }
                    player.sendMessage(AcuaticLostWealth.messages.rodGiven);
                }
            } else if(args[0].equalsIgnoreCase("reload")) {
                if(!sender.hasPermission("acuaticlostwealth.command.reload")) {
                    sender.sendMessage(AcuaticLostWealth.messages.noPermission);
                    return false;
                }

                plugin.reloadConfiguration();
                sender.sendMessage(AcuaticLostWealth.messages.reload);
            } else if(args[0].equalsIgnoreCase("double")) {
                if(!sender.hasPermission("acuaticlostwealth.command.double")) {
                    sender.sendMessage(AcuaticLostWealth.messages.noPermission);
                    return false;
                }

                if(args.length < 2) {
                    sender.sendMessage(AcuaticLostWealth.messages.notEnoughArgs);
                    sender.sendMessage(AcuaticLostWealth.messages.doubleDropArguments);
                    return false;
                }

                utilities.addDoubleDropChance(player.getInventory().getItemInMainHand(), Double.parseDouble(args[1]));
                sender.sendMessage(AcuaticLostWealth.messages.doubleDropAdded);
            } else if(args[0].equalsIgnoreCase("itemChance")) {
                if(!sender.hasPermission("acuaticlostwealth.command.itemChance")) {
                    sender.sendMessage(AcuaticLostWealth.messages.noPermission);
                    return false;
                }

                if(args.length < 2) {
                    sender.sendMessage(AcuaticLostWealth.messages.notEnoughArgs);
                    sender.sendMessage(AcuaticLostWealth.messages.itemChanceArguments);
                    return false;
                }

                utilities.addItemChance(player.getInventory().getItemInMainHand(), Double.parseDouble(args[1]));
                sender.sendMessage(AcuaticLostWealth.messages.itemChanceAdded);
            } else if(args[0].equalsIgnoreCase("creatureChance")) {
                if(!sender.hasPermission("acuaticlostwealth.command.creatureChance")) {
                    sender.sendMessage(AcuaticLostWealth.messages.noPermission);
                    return false;
                }

                if(args.length < 2) {
                    sender.sendMessage(AcuaticLostWealth.messages.notEnoughArgs);
                    sender.sendMessage(AcuaticLostWealth.messages.creatureChanceArguments);
                    return false;
                }

                utilities.addCreatureChance(player.getInventory().getItemInMainHand(), Double.parseDouble(args[1]));
                sender.sendMessage(AcuaticLostWealth.messages.creatureChanceAdded);
            } else if(args[0].equalsIgnoreCase("trophyChance")) {
                if(!sender.hasPermission("acuaticlostwealth.command.trophyChance")) {
                    sender.sendMessage(AcuaticLostWealth.messages.noPermission);
                    return false;
                }

                if(args.length < 2) {
                    sender.sendMessage(AcuaticLostWealth.messages.notEnoughArgs);
                    sender.sendMessage(AcuaticLostWealth.messages.trophyChanceArguments);
                    return false;
                }

                utilities.addTrophyChance(player.getInventory().getItemInMainHand(), Double.parseDouble(args[1]));
                sender.sendMessage(AcuaticLostWealth.messages.trophyChanceAdded);
            } else if(args[0].equalsIgnoreCase("boostRarity")) {
                if(!sender.hasPermission("acuaticlostwealth.command.boostRarity")) {
                    sender.sendMessage(AcuaticLostWealth.messages.noPermission);
                    return false;
                }

                if(args.length < 3) {
                    sender.sendMessage(AcuaticLostWealth.messages.notEnoughArgs);
                    sender.sendMessage(AcuaticLostWealth.messages.boostRarityArguments);
                    return false;
                }

                String rarity = args[1];
                double percent = Double.parseDouble(args[2]);
                utilities.addBoostRarityChance(player.getInventory().getItemInMainHand(), percent, rarity);
                sender.sendMessage(AcuaticLostWealth.messages.boostRarityAdded.replace("%rarity%", rarity));
            } else if(args[0].equalsIgnoreCase("bait")) {
                if(!sender.hasPermission("acuaticlostwealth.command.bait")) {
                    sender.sendMessage(AcuaticLostWealth.messages.noPermission);
                    return false;
                }

                if(args.length < 2) {
                    sender.sendMessage(AcuaticLostWealth.messages.notEnoughArgs);
                    sender.sendMessage(AcuaticLostWealth.messages.baitArguments);
                    return false;
                }

                int amount = 1;
                if(args.length > 2) {
                    amount = Integer.parseInt(args[2]);
                    player = Bukkit.getPlayer(args[3]);
                }

                Bait bait = new Bait(AcuaticLostWealth.config.baits.get(args[1]));
                bait.setAmount(amount);
                if(player.getInventory().firstEmpty() == -1) {
                    player.getWorld().dropItem(player.getLocation(), bait);
                } else {
                    player.getInventory().addItem(bait);
                }
                player.sendMessage(AcuaticLostWealth.messages.baitGiven.replace("%bait%", bait.getItemMeta().getDisplayName()));
            } else if(args[0].equalsIgnoreCase("trophy")) {
                if(!sender.hasPermission("acuaticlostwealth.command.trophy")) {
                    sender.sendMessage(AcuaticLostWealth.messages.noPermission);
                    return false;
                }

                if(args.length < 3) {
                    sender.sendMessage(AcuaticLostWealth.messages.notEnoughArgs);
                    sender.sendMessage(AcuaticLostWealth.messages.trophyArguments);
                    return false;
                }

                if(args.length > 3) {
                    player = Bukkit.getPlayer(args[3]);
                }

                Trophy trophy = AcuaticLostWealth.utilities.searchTrophy(args[1]);
                TrophyRarity rarity = AcuaticLostWealth.config.trophyRarities.get(args[2]);
                TrophyItem trophyItem = new TrophyItem(trophy, rarity);
                if(player.getInventory().firstEmpty() == -1) {
                    player.getWorld().dropItem(player.getLocation(), trophyItem);
                } else {
                    player.getInventory().addItem(trophyItem);
                }
                player.sendMessage(AcuaticLostWealth.messages.trophyGiven.replace("%trophy%", trophy.getName())
                        .replace("%rarity%", rarity.getName()));
            } else if(args[0].equalsIgnoreCase("list")) {
                if(!sender.hasPermission("acuaticlostwealth.command.list")) {
                    sender.sendMessage(AcuaticLostWealth.messages.noPermission);
                    return false;
                }

                player.sendMessage(AcuaticLostWealth.messages.trophyListHeaderFooter);
                for(PlayerTrophy playerTrophy : AcuaticLostWealth.playerTrophies.get(player)) {
                    Trophy trophy = playerTrophy.getTrophy();
                    player.sendMessage(PlaceholderAPI.setPlaceholders(player, AcuaticLostWealth.messages.trophyListLine
                            .replace("%trophy%", trophy.getName())
                            .replace("%trophyid%", trophy.getId())));
                }
                player.sendMessage(AcuaticLostWealth.messages.trophyListHeaderFooter);
            }
        }
        return true;
    }
}
