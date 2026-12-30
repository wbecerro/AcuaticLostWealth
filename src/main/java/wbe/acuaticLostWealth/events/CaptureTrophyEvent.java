package wbe.acuaticLostWealth.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import wbe.acuaticLostWealth.config.Trophy;
import wbe.acuaticLostWealth.config.TrophyRarity;

public class CaptureTrophyEvent extends Event implements Cancellable {

    private Player player;

    private Trophy trophy;

    private TrophyRarity rarity;

    private int amount;

    private boolean isCancelled;

    private static final HandlerList handlers = new HandlerList();

    public CaptureTrophyEvent(Player player, Trophy trophy, TrophyRarity rarity, int amount) {
        this.player = player;
        this.trophy = trophy;
        this.rarity = rarity;
        this.amount = amount;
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

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    @Override
    public boolean isCancelled() {
        return isCancelled;
    }

    @Override
    public void setCancelled(boolean isCancelled) {
        this.isCancelled = isCancelled;
    }
}
