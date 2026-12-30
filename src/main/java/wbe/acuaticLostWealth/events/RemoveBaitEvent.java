package wbe.acuaticLostWealth.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import wbe.acuaticLostWealth.config.BaitType;

public class RemoveBaitEvent extends Event implements Cancellable {

    private Player player;

    private BaitType baitType;

    private boolean isCancelled;

    private static final HandlerList handlers = new HandlerList();

    public RemoveBaitEvent(Player player, BaitType baitType) {
        this.player = player;
        this.baitType = baitType;
    }

    public Player getPlayer() {
        return player;
    }

    public BaitType getBaitType() {
        return baitType;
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
