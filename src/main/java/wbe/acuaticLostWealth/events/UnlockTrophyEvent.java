package wbe.acuaticLostWealth.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import wbe.acuaticLostWealth.config.Trophy;
import wbe.acuaticLostWealth.config.TrophyRarity;

public class UnlockTrophyEvent extends Event {

    private Player player;

    private Trophy trophy;

    private TrophyRarity rarity;

    private static final HandlerList handlers = new HandlerList();

    public UnlockTrophyEvent(Player player, Trophy trophy, TrophyRarity rarity) {
        this.player = player;
        this.trophy = trophy;
        this.rarity = rarity;
    }

    public Player getPlayer() {
        return player;
    }

    public Trophy getTrophy() {
        return trophy;
    }

    public TrophyRarity getRarity() {
        return rarity;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }
}
